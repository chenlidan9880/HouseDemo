package com.example.service;

import com.example.dto.PropertyCreateRequest;
import com.example.dto.PropertyPricingRequest;
import com.example.dto.PropertySearchRequest;
import com.example.dto.PropertyUpdateRequest;
import com.example.entity.Property;
import com.example.entity.PropertyImage;
import com.example.entity.User;
import com.example.exception.BusinessException;
import com.example.mapper.PropertyImageMapper;
import com.example.mapper.PropertyMapper;
import com.example.service.NotificationService;
import com.example.service.UserService;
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

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserService userService;

    /**
     * 查询房源列表（包含封面图）
     */
    public List<Property> getPropertyList() {
        List<Property> properties = propertyMapper.findList();
        // 为每个房源查询封面图
        for (Property property : properties) {
            PropertyImage coverImage = propertyImageMapper.findCoverImage(property.getId());
            if (coverImage != null) {
                property.setCoverImageUrl(coverImage.getImageUrl());
            }
        }
        return properties;
    }

    /**
     * 根据ID获取房源详情（包含图片）
     */
    public Property getPropertyById(Long id) {
        if (id == null) {
            throw new BusinessException("房源ID不能为空");
        }
        Property property = propertyMapper.findById(id);
        if (property == null) {
            throw new BusinessException("房源不存在");
        }
        // 查询并设置房源图片
        List<PropertyImage> images = propertyImageMapper.findByPropertyId(id);
        property.setImages(images);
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
        // 新增房源默认为"待上架"状态：3-已下架 / 待上架
        property.setStatus(3);
        property.setIsVerified(0);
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
            // 获取封面图索引，默认为0
            int coverIndex = request.getCoverImageIndex() != null ? request.getCoverImageIndex() : 0;
            for (String url : request.getImageUrls()) {
                if (url == null || url.trim().isEmpty()) {
                    continue;
                }
                PropertyImage image = new PropertyImage();
                image.setPropertyId(property.getId());
                image.setImageUrl(url.trim());
                // 根据封面图索引设置图片类型
                image.setImageType(sort == coverIndex ? 2 : 1);
                image.setSortOrder(sort++);
                propertyImageMapper.insertImage(image);
            }
        }

        Property createdProperty = propertyMapper.findById(property.getId());
        
        // 通知管理员审核新房源
        try {
            List<User> admins = userService.getAdmins();
            for (User admin : admins) {
                notificationService.sendPropertyAuditNotification(
                        admin.getId(),
                        createdProperty.getId(),
                        createdProperty.getTitle()
                );
            }
        } catch (Exception e) {
            // 记录日志，不影响主流程
            e.printStackTrace();
        }
        
        return createdProperty;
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

    /**
     * 搜索房源（包含封面图）
     */
    public List<Property> searchProperties(PropertySearchRequest request) {
        // 计算分页偏移量，避免在XML中进行数学运算
        if (request.getPage() != null && request.getPageSize() != null) {
            long offset = (request.getPage() - 1) * request.getPageSize();
            request.setOffset(offset);
        }
        List<Property> properties = propertyMapper.searchProperties(request);
        // 为每个房源查询封面图
        for (Property property : properties) {
            PropertyImage coverImage = propertyImageMapper.findCoverImage(property.getId());
            if (coverImage != null) {
                property.setCoverImageUrl(coverImage.getImageUrl());
            }
        }
        return properties;
    }
    
    /**
     * 管理员：获取待审核的房源列表
     */
    public List<Property> getUnverifiedProperties() {
        return propertyMapper.findUnverifiedProperties();
    }
    
    /**
     * 管理员：审核房源
     * @param propertyId 房源ID
     * @param isVerified 审核状态：1-审核通过 2-审核驳回
     */
    public void verifyProperty(Long propertyId, Integer isVerified) {
        Property property = propertyMapper.findById(propertyId);
        if (property == null) {
            throw new BusinessException("房源不存在");
        }
        if (isVerified != 1 && isVerified != 2) {
            throw new BusinessException("审核状态无效");
        }
        int rows = propertyMapper.updateVerificationStatus(propertyId, isVerified);
        if (rows <= 0) {
            throw new BusinessException("审核房源失败");
        }
        // 审核通过后自动上架
        if (isVerified == 1) {
            property.setStatus(1);
            propertyMapper.updateProperty(property);
        }
    }

    // ==================== 数据管理功能（管理员）====================

    /**
     * 获取房源列表（用于管理员数据管理）
     */
    public List<Property> getPropertyListForAdmin(Integer status, String city) {
        return propertyMapper.selectAllForExport(status, city);
    }

    /**
     * 批量更新房源状态
     */
    public void batchUpdateStatus(List<Long> propertyIds, Integer status) {
        if (propertyIds == null || propertyIds.isEmpty()) {
            throw new BusinessException("房源ID列表不能为空");
        }
        for (Long propertyId : propertyIds) {
            Property property = propertyMapper.findById(propertyId);
            if (property == null) {
                throw new BusinessException("房源不存在: " + propertyId);
            }
            int rows = propertyMapper.updateStatus(propertyId, status);
            if (rows <= 0) {
                throw new BusinessException("更新房源状态失败: " + propertyId);
            }
        }
    }
}


