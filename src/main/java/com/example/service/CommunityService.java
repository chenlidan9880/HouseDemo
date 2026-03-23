package com.example.service;

import com.example.entity.CommunityQuestion;
import com.example.entity.CommunityAnswer;
import com.example.entity.QuestionCategory;
import com.example.entity.ContentReport;
import com.example.entity.QuestionLike;
import com.example.entity.AnswerLike;
import com.example.entity.QuestionFavorite;
import com.example.entity.User;
import com.example.exception.BusinessException;
import com.example.mapper.CommunityQuestionMapper;
import com.example.mapper.CommunityAnswerMapper;
import com.example.mapper.QuestionCategoryMapper;
import com.example.mapper.ContentReportMapper;
import com.example.mapper.QuestionLikeMapper;
import com.example.mapper.AnswerLikeMapper;
import com.example.mapper.QuestionFavoriteMapper;
import com.example.service.NotificationService;
import com.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 社区问答服务类
 */
@Service
public class CommunityService {

    @Autowired
    private CommunityQuestionMapper questionMapper;

    @Autowired
    private CommunityAnswerMapper answerMapper;

    @Autowired
    private ContentReportMapper reportMapper;

    @Autowired
    private QuestionCategoryMapper categoryMapper;

    @Autowired
    private QuestionLikeMapper questionLikeMapper;

    @Autowired
    private AnswerLikeMapper answerLikeMapper;

    @Autowired
    private QuestionFavoriteMapper questionFavoriteMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    // 敏感词列表（实际项目中应该从配置文件或数据库加载）
    private static final String[] SENSITIVE_WORDS = {
        "暴力", "色情", "赌博", "毒品", "诈骗", "反动", "恐怖"
    };

    /**
     * 敏感词检测
     */
    private boolean containsSensitiveWords(String content) {
        if (content == null || content.isEmpty()) {
            return false;
        }
        for (String word : SENSITIVE_WORDS) {
            if (content.contains(word)) {
                return true;
            }
        }
        return false;
    }

    // ==================== 分类相关 ====================

    /**
     * 获取所有启用的分类
     */
    public List<QuestionCategory> getAllEnabledCategories() {
        return categoryMapper.findAllEnabled();
    }

    /**
     * 获取所有分类（管理员用）
     */
    public List<QuestionCategory> getAllCategories() {
        return categoryMapper.findAll();
    }

    /**
     * 创建分类
     */
    @Transactional
    public QuestionCategory createCategory(QuestionCategory category) {
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new BusinessException("分类名称不能为空");
        }
        categoryMapper.insert(category);
        return category;
    }

    /**
     * 更新分类
     */
    @Transactional
    public QuestionCategory updateCategory(QuestionCategory category) {
        if (category.getId() == null) {
            throw new BusinessException("分类ID不能为空");
        }
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new BusinessException("分类名称不能为空");
        }
        categoryMapper.update(category);
        return categoryMapper.findById(category.getId());
    }

    /**
     * 删除分类
     */
    @Transactional
    public void deleteCategory(Long id) {
        // 检查分类下是否有问题
        int questionCount = questionMapper.countByCategoryId(id);
        if (questionCount > 0) {
            throw new BusinessException("该分类下存在" + questionCount + "个问题，无法删除。请先删除或转移分类下的问题。");
        }
        categoryMapper.deleteById(id);
    }

    // ==================== 问题相关 ====================

    /**
     * 创建问题
     * 优化：无敏感词直接发布，有敏感词才需审核
     */
    @Transactional
    public CommunityQuestion createQuestion(Long userId, Long categoryId, String title, String content) {
        // 1. 验证参数
        if (categoryId == null) {
            throw new BusinessException("请选择问题分类");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new BusinessException("问题标题不能为空");
        }
        if (title.length() > 120) {
            throw new BusinessException("问题标题不能超过120字");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException("问题内容不能为空");
        }

        // 2. 验证分类是否存在
        QuestionCategory category = categoryMapper.findById(categoryId);
        if (category == null || category.getStatus() != 1) {
            throw new BusinessException("所选分类不存在或已禁用");
        }

        // 3. 敏感词检测 - 无敏感词直接发布，有敏感词需审核
        boolean hasSensitiveWords = containsSensitiveWords(title) || containsSensitiveWords(content);
        int initialStatus = hasSensitiveWords ? 3 : 1; // 3=待审核, 1=正常发布

        // 4. 创建问题
        CommunityQuestion question = new CommunityQuestion();
        question.setUserId(userId);
        question.setCategoryId(categoryId);
        question.setTitle(title.trim());
        question.setContent(content.trim());
        question.setQuestionStatus(initialStatus);

        questionMapper.insert(question);
        CommunityQuestion saved = questionMapper.findById(question.getId());
        
        // 返回提示信息
        if (hasSensitiveWords) {
            saved.setRejectReason("内容包含敏感词，需管理员审核后发布");
            
            // 通知管理员审核问题
            try {
                List<User> admins = userService.getAdmins();
                for (User admin : admins) {
                    notificationService.sendCommunityQuestionNotification(
                            admin.getId(),
                            saved.getId(),
                            saved.getTitle()
                    );
                }
            } catch (Exception e) {
                // 记录日志，不影响主流程
                e.printStackTrace();
            }
        }
        return saved;
    }

    /**
     * 获取问题详情
     */
    public CommunityQuestion getQuestionDetail(Long id) {
        CommunityQuestion question = questionMapper.findById(id);
        if (question == null) {
            throw new BusinessException("问题不存在");
        }
        // 增加浏览量
        questionMapper.incrementViewCount(id);
        return question;
    }

    /**
     * 获取已发布的问题列表
     */
    public List<CommunityQuestion> getPublishedQuestions(Long categoryId) {
        return questionMapper.findPublishedQuestions(categoryId);
    }

    /**
     * 获取置顶问题
     */
    public List<CommunityQuestion> getPinnedQuestions() {
        return questionMapper.findPinnedQuestions();
    }

    /**
     * 获取用户的问题列表
     */
    public List<CommunityQuestion> getUserQuestions(Long userId) {
        return questionMapper.findByUserId(userId);
    }

    /**
     * 获取所有问题（管理员用）
     */
    public List<CommunityQuestion> getAllQuestions() {
        return questionMapper.findAllQuestions();
    }

    /**
     * 获取待审核的问题（管理员用）
     */
    public List<CommunityQuestion> getPendingQuestions() {
        return questionMapper.findPendingQuestions();
    }

    /**
     * 审核问题
     */
    @Transactional
    public void auditQuestion(Long adminId, Long questionId, Integer status, String rejectReason) {
        if (status != 1 && status != 4) {
            throw new BusinessException("审核状态不正确");
        }
        if (status == 4 && (rejectReason == null || rejectReason.trim().isEmpty())) {
            throw new BusinessException("驳回原因不能为空");
        }

        CommunityQuestion question = questionMapper.findById(questionId);
        if (question == null) {
            throw new BusinessException("问题不存在");
        }
        if (question.getQuestionStatus() != 3) {
            throw new BusinessException("该问题不在待审核状态");
        }

        Map<String, Object> params = new HashMap<>();
        params.put("id", questionId);
        params.put("status", status);
        params.put("rejectReason", status == 4 ? rejectReason : null);

        questionMapper.auditQuestion(params);
    }

    /**
     * 删除问题
     */
    @Transactional
    public void deleteQuestion(Long userId, Long questionId) {
        CommunityQuestion question = questionMapper.findById(questionId);
        if (question == null) {
            throw new BusinessException("问题不存在");
        }
        // 只有问题发布者或管理员可以删除
        // TODO: 需要检查用户角色
        if (!question.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此问题");
        }
        questionMapper.deleteById(questionId);
    }

    /**
     * 置顶/取消置顶问题
     */
    @Transactional
    public void togglePinQuestion(Long questionId, Integer isPinned) {
        if (isPinned != 0 && isPinned != 1) {
            throw new BusinessException("置顶状态不正确");
        }
        CommunityQuestion question = questionMapper.findById(questionId);
        if (question == null) {
            throw new BusinessException("问题不存在");
        }
        Map<String, Object> params = new HashMap<>();
        params.put("id", questionId);
        params.put("isPinned", isPinned);
        questionMapper.updatePinnedStatus(params);
    }

    // ==================== 回答相关 ====================

    /**
     * 创建回答
     * 优化：无敏感词直接发布，有敏感词才需审核
     */
    @Transactional
    public CommunityAnswer createAnswer(Long userId, Long questionId, Long parentId, String content) {
        // 1. 验证参数
        if (content == null || content.trim().isEmpty()) {
            throw new BusinessException("回答内容不能为空");
        }

        // 2. 验证问题是否存在且已发布
        CommunityQuestion question = questionMapper.findById(questionId);
        if (question == null) {
            throw new BusinessException("问题不存在");
        }
        if (question.getQuestionStatus() != 1) {
            throw new BusinessException("该问题未发布，无法回答");
        }

        // 3. 验证父回答是否存在
        if (parentId != null) {
            CommunityAnswer parentAnswer = answerMapper.findById(parentId);
            if (parentAnswer == null) {
                throw new BusinessException("回复的回答不存在");
            }
            if (!parentAnswer.getQuestionId().equals(questionId)) {
                throw new BusinessException("回复的回答不属于该问题");
            }
        }

        // 4. 敏感词检测 - 无敏感词直接发布，有敏感词需审核
        boolean hasSensitiveWords = containsSensitiveWords(content);
        int initialStatus = hasSensitiveWords ? 3 : 1; // 3=待审核, 1=正常发布

        // 5. 创建回答
        CommunityAnswer answer = new CommunityAnswer();
        answer.setQuestionId(questionId);
        answer.setUserId(userId);
        answer.setParentId(parentId);
        answer.setContent(content.trim());
        answer.setAnswerStatus(initialStatus);

        answerMapper.insert(answer);

        // 6. 增加问题回答数
        questionMapper.incrementAnswerCount(questionId);

        CommunityAnswer saved = answerMapper.findById(answer.getId());
        if (hasSensitiveWords) {
            // 可以通过扩展字段返回提示
        }
        return saved;
    }

    /**
     * 获取问题的回答列表
     */
    public List<CommunityAnswer> getQuestionAnswers(Long questionId) {
        return answerMapper.findByQuestionId(questionId);
    }

    /**
     * 获取用户的回答列表
     */
    public List<CommunityAnswer> getUserAnswers(Long userId) {
        return answerMapper.findByUserId(userId);
    }

    /**
     * 获取所有回答（管理员用）
     */
    public List<CommunityAnswer> getAllAnswers() {
        return answerMapper.findAllAnswers();
    }

    /**
     * 获取待审核的回答（管理员用）
     */
    public List<CommunityAnswer> getPendingAnswers() {
        return answerMapper.findPendingAnswers();
    }

    /**
     * 审核回答
     */
    @Transactional
    public void auditAnswer(Long adminId, Long answerId, Integer status) {
        if (status != 1 && status != 2 && status != 4) {
            throw new BusinessException("审核状态不正确");
        }

        CommunityAnswer answer = answerMapper.findById(answerId);
        if (answer == null) {
            throw new BusinessException("回答不存在");
        }

        Map<String, Object> params = new HashMap<>();
        params.put("id", answerId);
        params.put("status", status);

        answerMapper.auditAnswer(params);
    }

    /**
     * 删除回答
     */
    @Transactional
    public void deleteAnswer(Long userId, Long answerId) {
        CommunityAnswer answer = answerMapper.findById(answerId);
        if (answer == null) {
            throw new BusinessException("回答不存在");
        }
        // 只有回答发布者或管理员可以删除
        if (!answer.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此回答");
        }
        answerMapper.deleteById(answerId);
    }

    /**
     * 采纳回答
     */
    @Transactional
    public void acceptAnswer(Long userId, Long answerId) {
        CommunityAnswer answer = answerMapper.findById(answerId);
        if (answer == null) {
            throw new BusinessException("回答不存在");
        }

        CommunityQuestion question = questionMapper.findById(answer.getQuestionId());
        if (question == null) {
            throw new BusinessException("问题不存在");
        }

        // 只有问题发布者可以采纳回答
        if (!question.getUserId().equals(userId)) {
            throw new BusinessException("无权采纳此回答");
        }

        // 取消该问题其他回答的采纳状态
        answerMapper.cancelAcceptedByQuestionId(question.getId());

        // 采纳当前回答
        answerMapper.acceptAnswer(answerId);
    }

    /**
     * 点赞/取消点赞回答
     * @return true-点赞成功, false-取消点赞
     */
    @Transactional
    public boolean toggleLikeAnswer(Long userId, Long answerId) {
        CommunityAnswer answer = answerMapper.findById(answerId);
        if (answer == null) {
            throw new BusinessException("回答不存在");
        }
        
        // 检查是否已点赞
        AnswerLike existing = answerLikeMapper.findByUserAndAnswer(userId, answerId);
        if (existing != null) {
            // 已点赞，取消点赞
            answerLikeMapper.delete(userId, answerId);
            answerMapper.decrementLikeCount(answerId);
            return false;
        } else {
            // 未点赞，添加点赞
            AnswerLike record = new AnswerLike();
            record.setUserId(userId);
            record.setAnswerId(answerId);
            answerLikeMapper.insert(record);
            answerMapper.incrementLikeCount(answerId);
            return true;
        }
    }

    /**
     * 点赞/取消点赞问题
     * @return true-点赞成功, false-取消点赞
     */
    @Transactional
    public boolean toggleLikeQuestion(Long userId, Long questionId) {
        CommunityQuestion question = questionMapper.findById(questionId);
        if (question == null) {
            throw new BusinessException("问题不存在");
        }
        
        // 检查是否已点赞
        QuestionLike existing = questionLikeMapper.findByUserAndQuestion(userId, questionId);
        if (existing != null) {
            // 已点赞，取消点赞
            questionLikeMapper.delete(userId, questionId);
            questionMapper.decrementLikeCount(questionId);
            return false;
        } else {
            // 未点赞，添加点赞
            QuestionLike record = new QuestionLike();
            record.setUserId(userId);
            record.setQuestionId(questionId);
            questionLikeMapper.insert(record);
            questionMapper.incrementLikeCount(questionId);
            return true;
        }
    }

    /**
     * 检查用户是否点赞问题
     */
    public boolean hasLikedQuestion(Long userId, Long questionId) {
        return questionLikeMapper.findByUserAndQuestion(userId, questionId) != null;
    }

    /**
     * 检查用户是否点赞回答
     */
    public boolean hasLikedAnswer(Long userId, Long answerId) {
        return answerLikeMapper.findByUserAndAnswer(userId, answerId) != null;
    }

    /**
     * 获取用户对多个问题的点赞状态
     */
    public List<QuestionLike> getUserQuestionLikes(Long userId, List<Long> questionIds) {
        return questionLikeMapper.findByUserAndQuestions(userId, questionIds);
    }

    /**
     * 获取用户对多个回答的点赞状态
     */
    public List<AnswerLike> getUserAnswerLikes(Long userId, List<Long> answerIds) {
        return answerLikeMapper.findByUserAndAnswers(userId, answerIds);
    }

    // ==================== 收藏相关 ====================

    /**
     * 收藏/取消收藏问题
     * @return true-收藏成功, false-取消收藏
     */
    @Transactional
    public boolean toggleFavorite(Long userId, Long questionId) {
        CommunityQuestion question = questionMapper.findById(questionId);
        if (question == null) {
            throw new BusinessException("问题不存在");
        }
        
        // 检查是否已收藏
        QuestionFavorite existing = questionFavoriteMapper.findByUserAndQuestion(userId, questionId);
        if (existing != null) {
            // 已收藏，取消收藏
            questionFavoriteMapper.delete(userId, questionId);
            return false;
        } else {
            // 未收藏，添加收藏
            QuestionFavorite record = new QuestionFavorite();
            record.setUserId(userId);
            record.setQuestionId(questionId);
            questionFavoriteMapper.insert(record);
            return true;
        }
    }

    /**
     * 检查用户是否收藏问题
     */
    public boolean hasFavorited(Long userId, Long questionId) {
        return questionFavoriteMapper.findByUserAndQuestion(userId, questionId) != null;
    }

    /**
     * 获取用户的收藏列表
     */
    public List<QuestionFavorite> getUserFavorites(Long userId) {
        return questionFavoriteMapper.findByUserId(userId);
    }

    /**
     * 获取用户收藏的问题详情列表
     */
    public List<CommunityQuestion> getUserFavoriteQuestions(Long userId) {
        List<QuestionFavorite> favorites = questionFavoriteMapper.findByUserId(userId);
        return favorites.stream()
                .map(f -> questionMapper.findById(f.getQuestionId()))
                .filter(q -> q != null && q.getQuestionStatus() == 1)
                .collect(java.util.stream.Collectors.toList());
    }

    // ==================== 举报相关 ====================

    /**
     * 提交举报
     */
    @Transactional
    public ContentReport submitReport(Long reporterId, Integer targetType, Long targetId, 
                                       Integer reportType, String reason) {
        // 验证目标是否存在
        if (targetType == 1) {
            CommunityQuestion question = questionMapper.findById(targetId);
            if (question == null) {
                throw new BusinessException("举报的问题不存在");
            }
        } else if (targetType == 2) {
            CommunityAnswer answer = answerMapper.findById(targetId);
            if (answer == null) {
                throw new BusinessException("举报的回答不存在");
            }
        } else {
            throw new BusinessException("举报目标类型不正确");
        }

        // 创建举报记录
        ContentReport report = new ContentReport();
        report.setReporterId(reporterId);
        report.setTargetType(targetType);
        report.setTargetId(targetId);
        report.setReportType(reportType);
        report.setReason(reason);
        
        reportMapper.insert(report);
        ContentReport saved = reportMapper.findById(report.getId());
        
        // 通知管理员处理举报
        try {
            List<User> admins = userService.getAdmins();
            for (User admin : admins) {
                notificationService.sendReportNotification(
                        admin.getId(),
                        saved.getId(),
                        saved.getReason()
                );
            }
        } catch (Exception e) {
            // 记录日志，不影响主流程
            e.printStackTrace();
        }
        
        return saved;
    }

    /**
     * 获取待处理的举报列表
     */
    public List<ContentReport> getPendingReports() {
        return reportMapper.findPendingReports();
    }

    /**
     * 获取所有举报列表
     */
    public List<ContentReport> getAllReports() {
        return reportMapper.findAllReports();
    }

    /**
     * 获取用户的举报记录
     */
    public List<ContentReport> getUserReports(Long reporterId) {
        return reportMapper.findByReporterId(reporterId);
    }

    /**
     * 处理举报
     */
    @Transactional
    public void handleReport(Long adminId, Long reportId, Integer status, String handleResult, 
                              boolean deleteTarget) {
        if (status != 1 && status != 2) {
            throw new BusinessException("处理状态不正确");
        }

        ContentReport report = reportMapper.findById(reportId);
        if (report == null) {
            throw new BusinessException("举报记录不存在");
        }
        if (report.getStatus() != 0) {
            throw new BusinessException("该举报已处理");
        }

        // 如果举报有效且需要删除目标内容
        if (status == 1 && deleteTarget) {
            if (report.getTargetType() == 1) {
                questionMapper.deleteById(report.getTargetId());
            } else if (report.getTargetType() == 2) {
                answerMapper.deleteById(report.getTargetId());
            }
        }

        // 更新举报状态
        report.setStatus(status);
        report.setHandlerId(adminId);
        report.setHandleResult(handleResult);
        reportMapper.updateStatus(report);
    }

    /**
     * 获取举报统计
     */
    public int getReportCount(Integer targetType, Long targetId) {
        return reportMapper.countByTarget(targetType, targetId);
    }
}
