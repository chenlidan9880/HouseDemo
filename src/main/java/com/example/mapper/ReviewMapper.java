package com.example.mapper;

import com.example.entity.Review;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评价Mapper接口
 */
@Mapper
public interface ReviewMapper {
    
    /**
     * 插入评价
     */
    int insert(Review review);
    
    /**
     * 根据ID查询评价
     */
    Review findById(Long id);
    
    /**
     * 根据预约ID查询评价
     */
    Review findByBookingId(Long bookingId);
    
    /**
     * 根据房源ID查询评价列表
     */
    List<Review> findByPropertyId(@Param("propertyId") Long propertyId);
    
    /**
     * 根据房东ID查询评价列表
     */
    List<Review> findByOwnerId(@Param("ownerId") Long ownerId);
    
    /**
     * 根据租客ID查询评价列表
     */
    List<Review> findByGuestId(@Param("guestId") Long guestId);
    
    /**
     * 房东回复评价
     */
    int replyReview(@Param("id") Long id, @Param("ownerReply") String ownerReply);
    
    /**
     * 删除评价（软删除）
     */
    int deleteById(Long id);
    
    /**
     * 计算房源平均评分
     */
    Double calculateAverageScore(@Param("propertyId") Long propertyId);

    /**
     * 统计房源评价数量
     */
    int countByPropertyId(@Param("propertyId") Long propertyId);

    /**
     * 查询所有评价（用于管理员数据管理）
     */
    List<Review> selectAllForAdmin(@Param("minRating") Integer minRating, @Param("maxRating") Integer maxRating);
}
