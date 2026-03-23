package com.example.mapper;

import com.example.entity.QuestionCategory;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 问题分类Mapper接口
 */
@Mapper
public interface QuestionCategoryMapper {

    /**
     * 插入分类
     */
    int insert(QuestionCategory category);

    /**
     * 根据ID查询分类
     */
    QuestionCategory findById(Long id);

    /**
     * 查询所有启用的分类
     */
    List<QuestionCategory> findAllEnabled();

    /**
     * 查询所有分类（管理员用）
     */
    List<QuestionCategory> findAll();

    /**
     * 更新分类
     */
    int update(QuestionCategory category);

    /**
     * 删除分类
     */
    int deleteById(Long id);
}
