package com.example.mapper;

import com.example.entity.QuestionLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 问题点赞Mapper接口
 */
@Mapper
public interface QuestionLikeMapper {

    /**
     * 插入点赞记录
     */
    int insert(QuestionLike record);

    /**
     * 删除点赞记录
     */
    int delete(@Param("userId") Long userId, @Param("questionId") Long questionId);

    /**
     * 查询用户是否点赞
     */
    QuestionLike findByUserAndQuestion(@Param("userId") Long userId, @Param("questionId") Long questionId);

    /**
     * 查询用户对多个问题的点赞状态
     */
    List<QuestionLike> findByUserAndQuestions(@Param("userId") Long userId, @Param("questionIds") List<Long> questionIds);

    /**
     * 查询问题的点赞数
     */
    int countByQuestion(@Param("questionId") Long questionId);
}
