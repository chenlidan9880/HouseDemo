package com.example.mapper;

import com.example.entity.Complaint;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 投诉Mapper接口
 */
@Mapper
public interface ComplaintMapper {

    /**
     * 插入投诉
     */
    int insert(Complaint complaint);

    /**
     * 根据ID查询投诉
     */
    Complaint findById(Long id);

    /**
     * 根据预约ID查询投诉
     */
    List<Complaint> findByBookingId(Long bookingId);

    /**
     * 查询租客的投诉列表
     */
    List<Complaint> findByGuestId(@Param("guestId") Long guestId);

    /**
     * 查询房东的投诉列表
     */
    List<Complaint> findByOwnerId(@Param("ownerId") Long ownerId);

    /**
     * 查询待处理的投诉列表
     */
    List<Complaint> findPendingComplaints();

    /**
     * 查询所有投诉列表
     */
    List<Complaint> findAllComplaints();

    /**
     * 处理投诉
     */
    int handleComplaint(Map<String, Object> params);

    /**
     * 更新投诉状态
     */
    int updateStatus(Map<String, Object> params);
}
