package com.example.service;

import com.example.entity.Review;
import com.example.entity.Booking;
import com.example.entity.Property;
import com.example.mapper.ReviewMapper;
import com.example.mapper.BookingMapper;
import com.example.mapper.PropertyMapper;
import com.example.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 评价服务类
 */
@Service
public class ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private BookingMapper bookingMapper;

    @Autowired
    private PropertyMapper propertyMapper;

    /**
     * 创建评价
     */
    @Transactional
    public Review createReview(Long guestId, Long bookingId, Integer cleanlinessScore,
                               Integer locationScore, Integer facilityScore, Integer serviceScore,
                               String content) {
        // 1. 验证预约是否存在
        Booking booking = bookingMapper.findById(bookingId);
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        // 2. 验证用户是否为预约人
        if (!booking.getGuestId().equals(guestId)) {
            throw new BusinessException("无权评价此订单");
        }

        // 3. 验证预约状态（已完成才能评价）
        if (booking.getStatus() != 3) {
            throw new BusinessException("订单完成后才能评价");
        }

        // 4. 验证是否已评价
        Review existingReview = reviewMapper.findByBookingId(bookingId);
        if (existingReview != null) {
            throw new BusinessException("该订单已评价");
        }

        // 5. 验证评分范围
        if (cleanlinessScore < 1 || cleanlinessScore > 5 ||
            locationScore < 1 || locationScore > 5 ||
            facilityScore < 1 || facilityScore > 5 ||
            serviceScore < 1 || serviceScore > 5) {
            throw new BusinessException("评分必须在1-5分之间");
        }

        // 6. 查询房源信息获取房东ID
        Property property = propertyMapper.findById(booking.getPropertyId());
        if (property == null) {
            throw new BusinessException("房源不存在");
        }

        // 7. 计算综合评分
        BigDecimal overallScore = BigDecimal.valueOf(cleanlinessScore + locationScore + facilityScore + serviceScore)
                .divide(BigDecimal.valueOf(4), 1, RoundingMode.HALF_UP);

        // 8. 创建评价
        Review review = new Review();
        review.setBookingId(bookingId);
        review.setPropertyId(booking.getPropertyId());
        review.setGuestId(guestId);
        review.setOwnerId(property.getOwnerId());
        review.setCleanlinessScore(cleanlinessScore);
        review.setLocationScore(locationScore);
        review.setFacilityScore(facilityScore);
        review.setServiceScore(serviceScore);
        review.setOverallScore(overallScore);
        review.setContent(content);

        int rows = reviewMapper.insert(review);
        if (rows <= 0 || review.getId() == null) {
            throw new BusinessException("创建评价失败");
        }

        // 9. 更新房源评分和评价数量
        updatePropertyRating(booking.getPropertyId());

        return review;
    }

    /**
     * 房东回复评价
     */
    public void replyReview(Long ownerId, Long reviewId, String ownerReply) {
        // 1. 验证评价是否存在
        Review review = reviewMapper.findById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }

        // 2. 验证是否为房东本人
        if (!review.getOwnerId().equals(ownerId)) {
            throw new BusinessException("无权回复此评价");
        }

        // 3. 验证回复内容
        if (ownerReply == null || ownerReply.trim().isEmpty()) {
            throw new BusinessException("回复内容不能为空");
        }

        int rows = reviewMapper.replyReview(reviewId, ownerReply);
        if (rows <= 0) {
            throw new BusinessException("回复评价失败");
        }
    }

    /**
     * 根据房源ID查询评价列表
     */
    public List<Review> getReviewsByPropertyId(Long propertyId) {
        return reviewMapper.findByPropertyId(propertyId);
    }

    /**
     * 根据房东ID查询评价列表
     */
    public List<Review> getReviewsByOwnerId(Long ownerId) {
        return reviewMapper.findByOwnerId(ownerId);
    }

    /**
     * 根据租客ID查询评价列表
     */
    public List<Review> getReviewsByGuestId(Long guestId) {
        return reviewMapper.findByGuestId(guestId);
    }

    /**
     * 根据ID查询评价
     */
    public Review getReviewById(Long id) {
        return reviewMapper.findById(id);
    }

    /**
     * 根据预约ID查询评价
     */
    public Review getReviewByBookingId(Long bookingId) {
        return reviewMapper.findByBookingId(bookingId);
    }

    /**
     * 更新房源评分
     */
    private void updatePropertyRating(Long propertyId) {
        Double averageScore = reviewMapper.calculateAverageScore(propertyId);
        int reviewCount = reviewMapper.countByPropertyId(propertyId);

        if (averageScore != null) {
            Property property = new Property();
            property.setId(propertyId);
            property.setRating(BigDecimal.valueOf(averageScore));
            property.setReviewCount(reviewCount);
            propertyMapper.updateRating(property);
        }
    }

    // ==================== 数据管理功能（管理员）====================

    /**
     * 获取评价列表（用于管理员数据管理）
     */
    public List<Review> getReviewListForAdmin(Integer minRating, Integer maxRating) {
        return reviewMapper.selectAllForAdmin(minRating, maxRating);
    }

    /**
     * 删除评价
     */
    @Transactional
    public void deleteReview(Long reviewId) {
        Review review = reviewMapper.findById(reviewId);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }

        // 删除评价
        int rows = reviewMapper.deleteById(reviewId);
        if (rows <= 0) {
            throw new BusinessException("删除评价失败");
        }

        // 更新房源评分
        updatePropertyRating(review.getPropertyId());
    }
}
