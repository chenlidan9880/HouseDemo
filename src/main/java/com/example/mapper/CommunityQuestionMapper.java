package com.example.mapper;

import com.example.entity.CommunityQuestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 社区问题Mapper接口
 */
@Mapper
public interface CommunityQuestionMapper {

    /**
     * 插入问题
     */
    int insert(CommunityQuestion question);

    /**
     * 根据ID查询问题
     */
    CommunityQuestion findById(Long id);

    /**
     * 查询问题列表（已审核通过的）
     */
    List<CommunityQuestion> findPublishedQuestions(@Param("categoryId") Long categoryId);

    /**
     * 查询所有问题（管理员用）
     */
    List<CommunityQuestion> findAllQuestions();

    /**
     * 查询待审核的问题
     */
    List<CommunityQuestion> findPendingQuestions();

    /**
     * 查询用户的问题列表
     */
    List<CommunityQuestion> findByUserId(@Param("userId") Long userId);

    /**
     * 更新问题
     */
    int update(CommunityQuestion question);

    /**
     * 审核问题
     */
    int auditQuestion(Map<String, Object> params);

    /**
     * 删除问题
     */
    int deleteById(Long id);

    /**
     * 置顶/取消置顶问题
     */
    int updatePinnedStatus(Map<String, Object> params);

    /**
     * 增加浏览量
     */
    int incrementViewCount(Long id);

    /**
     * 增加回答数
     */
    int incrementAnswerCount(Long id);

    /**
     * 查询置顶问题
     */
    List<CommunityQuestion> findPinnedQuestions();

    /**
     * 统计分类下的问题数量
     */
    int countByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 增加点赞数
     */
    int incrementLikeCount(Long id);

    /**
     * 减少点赞数
     */
    int decrementLikeCount(Long id);
}
