package com.example.mapper;

import com.example.dto.PropertySearchRequest;
import com.example.entity.Property;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 房源 MyBatis Mapper
 * 对应表：property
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

    /**
     * 搜索房源
     */
    List<Property> searchProperties(PropertySearchRequest request);
    
    /**
     * 查询待审核的房源列表
     */
    List<Property> findUnverifiedProperties();
    
    /**
     * 更新房源审核状态
     */
    int updateVerificationStatus(@Param("id") Long id, @Param("isVerified") Integer isVerified);
    
    /**
     * 更新房源评分和评价数量
     */
    int updateRating(Property property);

    /**
     * 查询所有房源（用于数据导出）
     */
    List<Property> selectAllForExport(@Param("status") Integer status, @Param("city") String city);
}


