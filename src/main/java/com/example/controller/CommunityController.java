package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.entity.CommunityQuestion;
import com.example.entity.CommunityAnswer;
import com.example.entity.QuestionCategory;
import com.example.entity.ContentReport;
import com.example.service.CommunityService;
import com.example.service.UserService;
import com.example.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 社区问答控制器
 */
@RestController
@RequestMapping("/api/community")
public class CommunityController {

    @Autowired
    private CommunityService communityService;

    @Autowired
    private UserService userService;

    // ==================== 分类相关 ====================

    /**
     * 获取所有启用的分类
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<QuestionCategory>>> getAllEnabledCategories() {
        try {
            List<QuestionCategory> categories = communityService.getAllEnabledCategories();
            return ResponseEntity.ok(ApiResponse.success(categories));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取所有分类（管理员用）
     */
    @GetMapping("/categories/all")
    public ResponseEntity<ApiResponse<List<QuestionCategory>>> getAllCategories(Authentication authentication) {
        try {
            // 验证管理员权限
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权访问"));
            }
            List<QuestionCategory> categories = communityService.getAllCategories();
            return ResponseEntity.ok(ApiResponse.success(categories));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 创建分类（管理员用）
     */
    @PostMapping("/categories")
    public ResponseEntity<ApiResponse<QuestionCategory>> createCategory(
            @RequestBody QuestionCategory category,
            Authentication authentication) {
        try {
            // 验证管理员权限
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权操作"));
            }
            QuestionCategory created = communityService.createCategory(category);
            return ResponseEntity.ok(ApiResponse.success("创建分类成功", created));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 更新分类（管理员用）
     */
    @PutMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<QuestionCategory>> updateCategory(
            @PathVariable Long id,
            @RequestBody QuestionCategory category,
            Authentication authentication) {
        try {
            // 验证管理员权限
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权操作"));
            }
            category.setId(id);
            QuestionCategory updated = communityService.updateCategory(category);
            return ResponseEntity.ok(ApiResponse.success("更新分类成功", updated));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 删除分类（管理员用）
     */
    @DeleteMapping("/categories/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            // 验证管理员权限
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权操作"));
            }
            communityService.deleteCategory(id);
            return ResponseEntity.ok(ApiResponse.success("删除分类成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==================== 问题相关 ====================

    /**
     * 创建问题
     */
    @PostMapping("/questions")
    public ResponseEntity<ApiResponse<CommunityQuestion>> createQuestion(
            @RequestBody Map<String, Object> params,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            Long categoryId = Long.valueOf(params.get("categoryId").toString());
            String title = (String) params.get("title");
            String content = (String) params.get("content");

            CommunityQuestion question = communityService.createQuestion(userId, categoryId, title, content);
            return ResponseEntity.ok(ApiResponse.success("问题提交成功，等待审核", question));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取问题详情
     */
    @GetMapping("/questions/{id}")
    public ResponseEntity<ApiResponse<CommunityQuestion>> getQuestionDetail(@PathVariable Long id) {
        try {
            CommunityQuestion question = communityService.getQuestionDetail(id);
            return ResponseEntity.ok(ApiResponse.success(question));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取已发布的问题列表
     */
    @GetMapping("/questions")
    public ResponseEntity<ApiResponse<List<CommunityQuestion>>> getPublishedQuestions(
            @RequestParam(required = false) Long categoryId) {
        try {
            List<CommunityQuestion> questions = communityService.getPublishedQuestions(categoryId);
            return ResponseEntity.ok(ApiResponse.success(questions));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取置顶问题
     */
    @GetMapping("/questions/pinned")
    public ResponseEntity<ApiResponse<List<CommunityQuestion>>> getPinnedQuestions() {
        try {
            List<CommunityQuestion> questions = communityService.getPinnedQuestions();
            return ResponseEntity.ok(ApiResponse.success(questions));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取用户的问题列表
     */
    @GetMapping("/questions/my")
    public ResponseEntity<ApiResponse<List<CommunityQuestion>>> getUserQuestions(Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            List<CommunityQuestion> questions = communityService.getUserQuestions(userId);
            return ResponseEntity.ok(ApiResponse.success(questions));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取所有问题（管理员用）
     */
    @GetMapping("/questions/all")
    public ResponseEntity<ApiResponse<List<CommunityQuestion>>> getAllQuestions(Authentication authentication) {
        try {
            // 验证管理员权限
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权访问"));
            }
            List<CommunityQuestion> questions = communityService.getAllQuestions();
            return ResponseEntity.ok(ApiResponse.success(questions));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取待审核的问题（管理员用）
     */
    @GetMapping("/questions/pending")
    public ResponseEntity<ApiResponse<List<CommunityQuestion>>> getPendingQuestions(Authentication authentication) {
        try {
            // 验证管理员权限
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权访问"));
            }
            List<CommunityQuestion> questions = communityService.getPendingQuestions();
            return ResponseEntity.ok(ApiResponse.success(questions));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 审核问题（管理员用）
     */
    @PostMapping("/questions/{id}/audit")
    public ResponseEntity<ApiResponse<Void>> auditQuestion(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params,
            Authentication authentication) {
        try {
            // 验证管理员权限
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权操作"));
            }
            Integer status = Integer.valueOf(params.get("status").toString());
            String rejectReason = (String) params.get("rejectReason");

            communityService.auditQuestion(user.getId(), id, status, rejectReason);
            String msg = status == 1 ? "审核通过" : "已驳回";
            return ResponseEntity.ok(ApiResponse.success(msg, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 删除问题
     */
    @DeleteMapping("/questions/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteQuestion(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            communityService.deleteQuestion(userId, id);
            return ResponseEntity.ok(ApiResponse.success("删除成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 置顶/取消置顶问题（管理员用）
     */
    @PostMapping("/questions/{id}/pin")
    public ResponseEntity<ApiResponse<Void>> togglePinQuestion(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params,
            Authentication authentication) {
        try {
            // 验证管理员权限
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权操作"));
            }
            Integer isPinned = Integer.valueOf(params.get("isPinned").toString());
            communityService.togglePinQuestion(id, isPinned);
            String msg = isPinned == 1 ? "置顶成功" : "取消置顶成功";
            return ResponseEntity.ok(ApiResponse.success(msg, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 点赞/取消点赞问题
     */
    @PostMapping("/questions/{id}/like")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleLikeQuestion(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            boolean liked = communityService.toggleLikeQuestion(userId, id);
            Map<String, Object> result = new HashMap<>();
            result.put("liked", liked);
            result.put("likeCount", communityService.getQuestionDetail(id).getLikeCount());
            String msg = liked ? "点赞成功" : "取消点赞成功";
            return ResponseEntity.ok(ApiResponse.success(msg, result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 查询用户是否点赞问题
     */
    @GetMapping("/questions/{id}/like")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkQuestionLike(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            boolean hasLiked = communityService.hasLikedQuestion(userId, id);
            Map<String, Object> result = new HashMap<>();
            result.put("hasLiked", hasLiked);
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==================== 收藏相关 ====================

    /**
     * 收藏/取消收藏问题
     */
    @PostMapping("/questions/{id}/favorite")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleFavorite(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            boolean favorited = communityService.toggleFavorite(userId, id);
            Map<String, Object> result = new HashMap<>();
            result.put("favorited", favorited);
            String msg = favorited ? "收藏成功" : "取消收藏成功";
            return ResponseEntity.ok(ApiResponse.success(msg, result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 查询用户是否收藏问题
     */
    @GetMapping("/questions/{id}/favorite")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkFavorite(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            boolean hasFavorited = communityService.hasFavorited(userId, id);
            Map<String, Object> result = new HashMap<>();
            result.put("hasFavorited", hasFavorited);
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取用户的收藏列表
     */
    @GetMapping("/favorites")
    public ResponseEntity<ApiResponse<List<CommunityQuestion>>> getUserFavorites(
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            List<CommunityQuestion> favorites = communityService.getUserFavoriteQuestions(userId);
            return ResponseEntity.ok(ApiResponse.success(favorites));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==================== 回答相关 ====================

    /**
     * 创建回答
     */
    @PostMapping("/answers")
    public ResponseEntity<ApiResponse<CommunityAnswer>> createAnswer(
            @RequestBody Map<String, Object> params,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            Long questionId = Long.valueOf(params.get("questionId").toString());
            Long parentId = params.get("parentId") != null ? 
                    Long.valueOf(params.get("parentId").toString()) : null;
            String content = (String) params.get("content");

            CommunityAnswer answer = communityService.createAnswer(userId, questionId, parentId, content);
            return ResponseEntity.ok(ApiResponse.success("回答提交成功，等待审核", answer));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取问题的回答列表
     */
    @GetMapping("/questions/{questionId}/answers")
    public ResponseEntity<ApiResponse<List<CommunityAnswer>>> getQuestionAnswers(@PathVariable Long questionId) {
        try {
            List<CommunityAnswer> answers = communityService.getQuestionAnswers(questionId);
            return ResponseEntity.ok(ApiResponse.success(answers));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取用户的回答列表
     */
    @GetMapping("/answers/my")
    public ResponseEntity<ApiResponse<List<CommunityAnswer>>> getUserAnswers(Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            List<CommunityAnswer> answers = communityService.getUserAnswers(userId);
            return ResponseEntity.ok(ApiResponse.success(answers));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取所有回答（管理员用）
     */
    @GetMapping("/answers/all")
    public ResponseEntity<ApiResponse<List<CommunityAnswer>>> getAllAnswers(Authentication authentication) {
        try {
            // 验证管理员权限
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权访问"));
            }
            List<CommunityAnswer> answers = communityService.getAllAnswers();
            return ResponseEntity.ok(ApiResponse.success(answers));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取待审核的回答（管理员用）
     */
    @GetMapping("/answers/pending")
    public ResponseEntity<ApiResponse<List<CommunityAnswer>>> getPendingAnswers(Authentication authentication) {
        try {
            // 验证管理员权限
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权访问"));
            }
            List<CommunityAnswer> answers = communityService.getPendingAnswers();
            return ResponseEntity.ok(ApiResponse.success(answers));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 审核回答（管理员用）
     */
    @PostMapping("/answers/{id}/audit")
    public ResponseEntity<ApiResponse<Void>> auditAnswer(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params,
            Authentication authentication) {
        try {
            // 验证管理员权限
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权操作"));
            }
            Integer status = Integer.valueOf(params.get("status").toString());

            communityService.auditAnswer(user.getId(), id, status);
            String msg = status == 1 ? "审核通过" : (status == 2 ? "已删除" : "已驳回");
            return ResponseEntity.ok(ApiResponse.success(msg, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 删除回答
     */
    @DeleteMapping("/answers/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAnswer(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            communityService.deleteAnswer(userId, id);
            return ResponseEntity.ok(ApiResponse.success("删除成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 采纳回答
     */
    @PostMapping("/answers/{id}/accept")
    public ResponseEntity<ApiResponse<Void>> acceptAnswer(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            communityService.acceptAnswer(userId, id);
            return ResponseEntity.ok(ApiResponse.success("采纳成功", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 点赞/取消点赞回答
     */
    @PostMapping("/answers/{id}/like")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleLikeAnswer(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            boolean liked = communityService.toggleLikeAnswer(userId, id);
            Map<String, Object> result = new HashMap<>();
            result.put("liked", liked);
            result.put("likeCount", communityService.getQuestionAnswers(null).stream()
                    .filter(a -> a.getId().equals(id))
                    .findFirst()
                    .map(CommunityAnswer::getLikeCount)
                    .orElse(0));
            String msg = liked ? "点赞成功" : "取消点赞成功";
            return ResponseEntity.ok(ApiResponse.success(msg, result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 查询用户是否点赞回答
     */
    @GetMapping("/answers/{id}/like")
    public ResponseEntity<ApiResponse<Map<String, Object>>> checkAnswerLike(
            @PathVariable Long id,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            boolean hasLiked = communityService.hasLikedAnswer(userId, id);
            Map<String, Object> result = new HashMap<>();
            result.put("hasLiked", hasLiked);
            return ResponseEntity.ok(ApiResponse.success(result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    // ==================== 举报相关 ====================

    /**
     * 提交举报
     */
    @PostMapping("/reports")
    public ResponseEntity<ApiResponse<ContentReport>> submitReport(
            @RequestBody Map<String, Object> params,
            Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            Integer targetType = Integer.valueOf(params.get("targetType").toString());
            Long targetId = Long.valueOf(params.get("targetId").toString());
            Integer reportType = Integer.valueOf(params.get("reportType").toString());
            String reason = (String) params.get("reason");

            ContentReport report = communityService.submitReport(userId, targetType, targetId, reportType, reason);
            return ResponseEntity.ok(ApiResponse.success("举报提交成功，我们会尽快处理", report));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取待处理的举报列表（管理员用）
     */
    @GetMapping("/reports/pending")
    public ResponseEntity<ApiResponse<List<ContentReport>>> getPendingReports(Authentication authentication) {
        try {
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权访问"));
            }
            List<ContentReport> reports = communityService.getPendingReports();
            return ResponseEntity.ok(ApiResponse.success(reports));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取所有举报列表（管理员用）
     */
    @GetMapping("/reports/all")
    public ResponseEntity<ApiResponse<List<ContentReport>>> getAllReports(Authentication authentication) {
        try {
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权访问"));
            }
            List<ContentReport> reports = communityService.getAllReports();
            return ResponseEntity.ok(ApiResponse.success(reports));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取用户的举报记录
     */
    @GetMapping("/reports/my")
    public ResponseEntity<ApiResponse<List<ContentReport>>> getUserReports(Authentication authentication) {
        try {
            Long userId = SecurityUtils.getCurrentUser(authentication).getId();
            List<ContentReport> reports = communityService.getUserReports(userId);
            return ResponseEntity.ok(ApiResponse.success(reports));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 处理举报（管理员用）
     */
    @PostMapping("/reports/{id}/handle")
    public ResponseEntity<ApiResponse<Void>> handleReport(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params,
            Authentication authentication) {
        try {
            var user = SecurityUtils.getCurrentUser(authentication);
            if (user.getUserType() != 3) {
                return ResponseEntity.status(403).body(ApiResponse.error("无权操作"));
            }
            Integer status = Integer.valueOf(params.get("status").toString());
            String handleResult = (String) params.get("handleResult");
            Boolean deleteTarget = params.get("deleteTarget") != null && 
                    Boolean.valueOf(params.get("deleteTarget").toString());

            communityService.handleReport(user.getId(), id, status, handleResult, deleteTarget);
            String msg = status == 1 ? "举报已处理，内容已删除" : "举报已处理，内容保留";
            return ResponseEntity.ok(ApiResponse.success(msg, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 获取内容的举报数量
     */
    @GetMapping("/reports/count")
    public ResponseEntity<ApiResponse<Integer>> getReportCount(
            @RequestParam Integer targetType,
            @RequestParam Long targetId) {
        try {
            int count = communityService.getReportCount(targetType, targetId);
            return ResponseEntity.ok(ApiResponse.success(count));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
