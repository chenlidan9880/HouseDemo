package com.example.controller;

import com.example.dto.ApiResponse;
import com.example.dto.PropertySearchRequest;
import com.example.entity.Property;
import com.example.service.PropertyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 房源查询控制器（用户端）
 */
@RestController
@RequestMapping("/api/properties")
@CrossOrigin(origins = "*")
public class PropertyController {

    @Autowired
    private PropertyService propertyService;

    /**
     * 房源列表
     * GET /api/properties
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Property>>> listProperties() {
        try {
            List<Property> list = propertyService.getPropertyList();
            return ResponseEntity.ok(ApiResponse.success("获取房源列表成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 房源详情
     * GET /api/properties/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Property>> getProperty(@PathVariable("id") Long id) {
        try {
            Property property = propertyService.getPropertyById(id);
            return ResponseEntity.ok(ApiResponse.success("获取房源详情成功", property));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * 搜索房源
     * POST /api/properties/search
     */
    @PostMapping("/search")
    public ResponseEntity<ApiResponse<List<Property>>> searchProperties(@RequestBody PropertySearchRequest request) {
        try {
            List<Property> list = propertyService.searchProperties(request);
            return ResponseEntity.ok(ApiResponse.success("搜索房源成功", list));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}





