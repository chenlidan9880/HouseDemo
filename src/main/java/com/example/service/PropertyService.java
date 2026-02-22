package com.example.service;

import com.example.dto.PropertyCreateRequest;
import com.example.dto.PropertyPricingRequest;
import com.example.dto.PropertyUpdateRequest;
import com.example.entity.Property;
import com.example.entity.PropertyImage;
import com.example.exception.BusinessException;
import com.example.mapper.PropertyImageMapper;
import com.example.mapper.PropertyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

/**
 * 房源业务服务层
 */
@Service
public class PropertyService {

    @Autowired
    private PropertyMapper propertyMapper;

    @Autowired
    private PropertyImageMapper propertyImageMapper;

    /**
     * 查询房源列表（简单版：返回全部或后续可扩展分页）
     */
    public List<Property> getPropertyList() {
        return propertyMapper.findList();
    }

    /**
     * 根据ID获取房源详情
     */
    public Property getPropertyById(Long id) {
        if (id == null) {
            throw new BusinessException("房源ID不能为空");
        }
        Property property = propertyMapper.findById(id);
        if (property == null) {
            throw new BusinessException("房源不存在");
        }
        return property;
    }

    /**
     * 房东：新增房源
     */
    public Property createProperty(Long ownerId, PropertyCreateRequest request) {
        if (ownerId == null) {
            throw new BusinessException("房东ID不能为空");
        }
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new BusinessException("房源标题不能为空");
        }
        if (request.getPricePerNight() == null) {
            throw new BusinessException("每晚价格不能为空");
        }

        Property property = new Property();
        property.setOwnerId(ownerId);
        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setPropertyType(request.getPropertyType());
        property.setRoomType(request.getRoomType());
        property.setArea(request.getArea());
        property.setMaxGuests(request.getMaxGuests());
        property.setPricePerNight(request.getPricePerNight());
        property.setCleaningFee(request.getCleaningFee());
        property.setSecurityDeposit(request.getSecurityDeposit());
        property.setAddress(request.getAddress());
        property.setCity(request.getCity());
        property.setDistrict(request.getDistrict());
        if (request.getCheckInTime() != null) {
            property.setCheckInTime(LocalTime.parse(request.getCheckInTime()));
        }
        if (request.getCheckOutTime() != null) {
            property.setCheckOutTime(LocalTime.parse(request.getCheckOutTime()));
        }
        // 新增房源默认为“待上架”状态：3-已下架 / 待上架
        property.setStatus(3);
        property.setIsVerified(false);
        property.setViewCount(0);
        property.setRating(null);
        property.setReviewCount(0);

        int rows = propertyMapper.insertProperty(property);
        if (rows <= 0 || property.getId() == null) {
            throw new BusinessException("创建房源失败");
        }

        // 保存图片（如果有）
        if (request.getImageUrls() != null) {
            int sort = 0;
            for (String url : request.getImageUrls()) {
                if (url == null || url.trim().isEmpty()) {
                    continue;
                }
                PropertyImage image = new PropertyImage();
                image.setPropertyId(property.getId());
                image.setImageUrl(url.trim());
                image.setImageType(sort == 0 ? 2 : 1); // 第一张作为封面
                image.setSortOrder(sort++);
                propertyImageMapper.insertImage(image);
            }
        }

        return propertyMapper.findById(property.getId());
    }

    /**
     * 房东：编辑房源
     */
    public Property updateProperty(Long ownerId, Long propertyId, PropertyUpdateRequest request) {
        Property property = propertyMapper.findById(propertyId);
        if (property == null || !ownerId.equals(property.getOwnerId())) {
            throw new BusinessException("无权编辑该房源或房源不存在");
        }

        if (request.getTitle() != null) {
            property.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            property.setDescription(request.getDescription());
        }
        if (request.getPropertyType() != null) {
            property.setPropertyType(request.getPropertyType());
        }
        if (request.getRoomType() != null) {
            property.setRoomType(request.getRoomType());
        }
        if (request.getArea() != null) {
            property.setArea(request.getArea());
        }
        if (request.getMaxGuests() != null) {
            property.setMaxGuests(request.getMaxGuests());
        }
        if (request.getPricePerNight() != null) {
            property.setPricePerNight(request.getPricePerNight());
        }
        if (request.getCleaningFee() != null) {
            property.setCleaningFee(request.getCleaningFee());
        }
        if (request.getSecurityDeposit() != null) {
            property.setSecurityDeposit(request.getSecurityDeposit());
        }
        if (request.getAddress() != null) {
            property.setAddress(request.getAddress());
        }
        if (request.getCity() != null) {
            property.setCity(request.getCity());
        }
        if (request.getDistrict() != null) {
            property.setDistrict(request.getDistrict());
        }
        if (request.getCheckInTime() != null) {
            property.setCheckInTime(LocalTime.parse(request.getCheckInTime()));
        }
        if (request.getCheckOutTime() != null) {
            property.setCheckOutTime(LocalTime.parse(request.getCheckOutTime()));
        }

        int rows = propertyMapper.updateProperty(property);
        if (rows <= 0) {
            throw new BusinessException("更新房源失败");
        }
        return propertyMapper.findById(propertyId);
    }

    /**
     * 房东：查询自己的房源列表
     */
    public List<Property> getPropertiesByOwner(Long ownerId) {
        return propertyMapper.findByOwnerId(ownerId);
    }

    /**
     * 房东：上架/下架房源
     */
    public void changeStatus(Long ownerId, Long propertyId, Integer status) {
        Property property = propertyMapper.findById(propertyId);
        if (property == null || !ownerId.equals(property.getOwnerId())) {
            throw new BusinessException("无权操作该房源或房源不存在");
        }
        int rows = propertyMapper.updateStatus(propertyId, status);
        if (rows <= 0) {
            throw new BusinessException("更新房源状态失败");
        }
    }

    /**
     * 房东：设置价格策略（基础价格字段）
     */
    public Property updatePricing(Long ownerId, Long propertyId, PropertyPricingRequest request) {
        Property property = propertyMapper.findById(propertyId);
        if (property == null || !ownerId.equals(property.getOwnerId())) {
            throw new BusinessException("无权设置该房源价格或房源不存在");
        }
        if (request.getPricePerNight() != null) {
            property.setPricePerNight(request.getPricePerNight());
        }
        if (request.getCleaningFee() != null) {
            property.setCleaningFee(request.getCleaningFee());
        }
        if (request.getSecurityDeposit() != null) {
            property.setSecurityDeposit(request.getSecurityDeposit());
        }
        int rows = propertyMapper.updateProperty(property);
        if (rows <= 0) {
            throw new BusinessException("更新房源价格失败");
        }
        return propertyMapper.findById(propertyId);
    }
}


