package com.example.mapper;

import com.example.entity.PropertyImage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 房源图片 Mapper
 */
public interface PropertyImageMapper {

    int insertImage(PropertyImage image);

    int deleteByPropertyId(@Param("propertyId") Long propertyId);

    List<PropertyImage> findByPropertyId(@Param("propertyId") Long propertyId);
}





