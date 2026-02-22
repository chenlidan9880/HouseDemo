package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.dto.PropertyCreateRequest;
import com.example.dto.PropertyPricingRequest;
import com.example.dto.PropertyUpdateRequest;
import com.example.entity.Property;
import com.example.entity.User;
import com.example.exception.BusinessException;
import com.example.security.SecurityUtils;
import com.example.service.PropertyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 房东房源管理控制器
 */
@RestController
@RequestMapping("/api/host/properties")
@CrossOrigin(origins = "*")
public class HostPropertyController {

    @Autowired
    private PropertyService propertyService;

    /**
     * 房东身份校验并返回当前用户（从认证上下文取用户，避免重复查库）
     */
    private User requireHost(Authentication authentication) {
        User user = SecurityUtils.getCurrentUser(authentication);
        if (user == null) {
            throw new BusinessException("未登录或认证信息无效");
        }
        if (user.getUserType() == null || user.getUserType() != 2) {
            throw new BusinessException("仅房东角色可以进行房源管理操作");
        }
        return user;
    }

    /**
     * 新增房源
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Property>> createProperty(
            @RequestBody PropertyCreateRequest request,
            Authentication authentication) {
        try {
            User host = requireHost(authentication);
            Property property = propertyService.createProperty(host.getId(), request);
            return ResponseEntity.ok(ApiResponse.success("创建房源成功", property));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 编辑房源
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Property>> updateProperty(
            @PathVariable("id") Long id,
            @RequestBody PropertyUpdateRequest request,
            Authentication authentication) {
        try {
            User host = requireHost(authentication);
            Property property = propertyService.updateProperty(host.getId(), id, request);
            return ResponseEntity.ok(ApiResponse.success("更新房源成功", property));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 房东自己的房源列表
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Property>>> listMyProperties(Authentication authentication) {
        try {
            User host = requireHost(authentication);
            List<Property> list = propertyService.getPropertiesByOwner(host.getId());
            return ResponseEntity.ok(ApiResponse.success("获取房东房源列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 房源上架
     */
    @PostMapping("/{id}/publish")
    public ResponseEntity<ApiResponse<Void>> publishProperty(
            @PathVariable("id") Long id,
            Authentication authentication) {
        try {
            User host = requireHost(authentication);
            // 状态 1-可租
            propertyService.changeStatus(host.getId(), id, 1);
            return ResponseEntity.ok(ApiResponse.success("房源已上架", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 房源下架
     */
    @PostMapping("/{id}/unpublish")
    public ResponseEntity<ApiResponse<Void>> unpublishProperty(
            @PathVariable("id") Long id,
            Authentication authentication) {
        try {
            User host = requireHost(authentication);
            // 状态 3-已下架
            propertyService.changeStatus(host.getId(), id, 3);
            return ResponseEntity.ok(ApiResponse.success("房源已下架", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 设置房源价格
     */
    @PutMapping("/{id}/pricing")
    public ResponseEntity<ApiResponse<Property>> updatePricing(
            @PathVariable("id") Long id,
            @RequestBody PropertyPricingRequest request,
            Authentication authentication) {
        try {
            User host = requireHost(authentication);
            Property property = propertyService.updatePricing(host.getId(), id, request);
            return ResponseEntity.ok(ApiResponse.success("更新房源价格成功", property));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}





