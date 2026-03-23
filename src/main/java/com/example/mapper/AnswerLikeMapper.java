package com.example.mapper;

import com.example.entity.AnswerLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 回答点赞Mapper接口
 */
@Mapper
public interface AnswerLikeMapper {

    /**
     * 插入点赞记录
     */
    int insert(AnswerLike record);

    /**
     * 删除点赞记录
     */
    int delete(@Param("userId") Long userId, @Param("answerId") Long answerId);

    /**
     * 查询用户是否点赞
     */
    AnswerLike findByUserAndAnswer(@Param("userId") Long userId, @Param("answerId") Long answerId);

    /**
     * 查询用户对多个回答的点赞状态
     */
    List<AnswerLike> findByUserAndAnswers(@Param("userId") Long userId, @Param("answerIds") List<Long> answerIds);

    /**
     * 查询回答的点赞数
     */
    int countByAnswer(@Param("answerId") Long answerId);
}
