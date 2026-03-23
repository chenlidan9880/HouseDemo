package com.example.mapper;

import com.example.entity.CommunityAnswer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 社区回答Mapper接口
 */
@Mapper
public interface CommunityAnswerMapper {

    /**
     * 插入回答
     */
    int insert(CommunityAnswer answer);

    /**
     * 根据ID查询回答
     */
    CommunityAnswer findById(Long id);

    /**
     * 查询问题的回答列表（已审核通过的）
     */
    List<CommunityAnswer> findByQuestionId(@Param("questionId") Long questionId);

    /**
     * 查询用户的回答列表
     */
    List<CommunityAnswer> findByUserId(@Param("userId") Long userId);

    /**
     * 查询所有回答（管理员用）
     */
    List<CommunityAnswer> findAllAnswers();

    /**
     * 查询待审核的回答
     */
    List<CommunityAnswer> findPendingAnswers();

    /**
     * 更新回答
     */
    int update(CommunityAnswer answer);

    /**
     * 审核回答
     */
    int auditAnswer(Map<String, Object> params);

    /**
     * 删除回答
     */
    int deleteById(Long id);

    /**
     * 采纳回答
     */
    int acceptAnswer(Long id);

    /**
     * 增加点赞数
     */
    int incrementLikeCount(Long id);

    /**
     * 减少点赞数
     */
    int decrementLikeCount(Long id);

    /**
     * 取消问题的已采纳状态
     */
    int cancelAcceptedByQuestionId(Long questionId);
}
