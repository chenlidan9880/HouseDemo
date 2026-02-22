package com.example.mapper;

import com.example.entity.Property;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 房源 MyBatis Mapper
 * 对应表：properties
 */
public interface PropertyMapper {

    /**
     * 新增房源
     */
    int insertProperty(Property property);

    /**
     * 根据ID查询房源
     */
    Property findById(@Param("id") Long id);

    /**
     * 查询房源列表（后续可扩展分页与条件筛选）
     */
    List<Property> findList();

    /**
     * 按房东查询房源列表
     */
    List<Property> findByOwnerId(@Param("ownerId") Long ownerId);

    /**
     * 更新房源基础信息
     */
    int updateProperty(Property property);

    /**
     * 更新房源状态（上架/下架等）
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
}


