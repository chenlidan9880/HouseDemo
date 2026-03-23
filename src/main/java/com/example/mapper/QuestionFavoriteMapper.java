package com.example.mapper;

import com.example.entity.QuestionFavorite;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 问题收藏Mapper接口
 */
@Mapper
public interface QuestionFavoriteMapper {

    /**
     * 插入收藏记录
     */
    int insert(QuestionFavorite record);

    /**
     * 删除收藏记录
     */
    int delete(@Param("userId") Long userId, @Param("questionId") Long questionId);

    /**
     * 查询用户是否收藏
     */
    QuestionFavorite findByUserAndQuestion(@Param("userId") Long userId, @Param("questionId") Long questionId);

    /**
     * 查询用户的收藏列表
     */
    List<QuestionFavorite> findByUserId(@Param("userId") Long userId);

    /**
     * 查询用户对多个问题的收藏状态
     */
    List<QuestionFavorite> findByUserAndQuestions(@Param("userId") Long userId, @Param("questionIds") List<Long> questionIds);

    /**
     * 查询问题的收藏数
     */
    int countByQuestion(@Param("questionId") Long questionId);
}
