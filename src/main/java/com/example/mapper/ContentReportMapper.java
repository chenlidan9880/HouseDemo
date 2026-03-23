package com.example.mapper;

import com.example.entity.ContentReport;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 内容举报Mapper
 */
@Mapper
public interface ContentReportMapper {
    
    int insert(ContentReport report);
    
    ContentReport findById(Long id);
    
    List<ContentReport> findPendingReports();
    
    List<ContentReport> findAllReports();
    
    List<ContentReport> findByReporterId(@Param("reporterId") Long reporterId);
    
    int updateStatus(ContentReport report);
    
    int countByTarget(@Param("targetType") Integer targetType, @Param("targetId") Long targetId);
}
