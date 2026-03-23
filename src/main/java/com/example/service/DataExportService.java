package com.example.service;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.example.entity.Booking;
import com.example.entity.Property;
import com.example.entity.User;
import com.example.mapper.BookingMapper;
import com.example.mapper.PropertyMapper;
import com.example.mapper.UserMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.Data;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class DataExportService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PropertyMapper propertyMapper;

    @Autowired
    private BookingMapper bookingMapper;

    /**
     * 导出用户数据为 Excel
     */
    public void exportUsersToExcel(HttpServletResponse response, Integer userType, Integer status) throws IOException {
        List<User> users = userMapper.selectAllForExport(userType, status);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("用户数据_" + getCurrentTime(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), UserExportVO.class)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("用户数据")
                .doWrite(convertToUserExportVO(users));
    }

    /**
     * 导出房源数据为 Excel
     */
    public void exportPropertiesToExcel(HttpServletResponse response, Integer status, String city) throws IOException {
        List<Property> properties = propertyMapper.selectAllForExport(status, city);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("房源数据_" + getCurrentTime(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), PropertyExportVO.class)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("房源数据")
                .doWrite(convertToPropertyExportVO(properties));
    }

    /**
     * 导出订单数据为 Excel
     */
    public void exportBookingsToExcel(HttpServletResponse response, String status, LocalDateTime startDate, LocalDateTime endDate) throws IOException {
        List<Booking> bookings = bookingMapper.selectAllForExport(status, startDate, endDate);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("订单数据_" + getCurrentTime(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), BookingExportVO.class)
                .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy())
                .sheet("订单数据")
                .doWrite(convertToBookingExportVO(bookings));
    }

    /**
     * 导出用户数据为 CSV
     */
    public void exportUsersToCsv(HttpServletResponse response, Integer userType, Integer status) throws IOException {
        List<User> users = userMapper.selectAllForExport(userType, status);

        response.setContentType("text/csv;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        String fileName = URLEncoder.encode("用户数据_" + getCurrentTime(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".csv");

        // 添加 BOM 以支持 Excel 打开 CSV 中文不乱码
        response.getOutputStream().write(0xEF);
        response.getOutputStream().write(0xBB);
        response.getOutputStream().write(0xBF);

        CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                .setHeader("用户ID", "用户名", "手机号", "邮箱", "用户类型", "账号状态", "创建时间")
                .build();

        try (OutputStreamWriter writer = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8);
             CSVPrinter csvPrinter = new CSVPrinter(writer, csvFormat)) {
            for (User user : users) {
                csvPrinter.printRecord(
                        user.getId(),
                        user.getUsername(),
                        user.getPhone(),
                        user.getEmail(),
                        getUserTypeText(user.getUserType()),
                        getStatusText(user.getStatus()),
                        user.getCreatedAt()
                );
            }
        }
    }

    /**
     * 导出房源数据为 CSV
     */
    public void exportPropertiesToCsv(HttpServletResponse response, Integer status, String city) throws IOException {
        List<Property> properties = propertyMapper.selectAllForExport(status, city);

        response.setContentType("text/csv;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        String fileName = URLEncoder.encode("房源数据_" + getCurrentTime(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".csv");

        // 添加 BOM
        response.getOutputStream().write(0xEF);
        response.getOutputStream().write(0xBB);
        response.getOutputStream().write(0xBF);

        CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                .setHeader("房源ID", "标题", "城市", "地址", "价格/晚", "房东", "状态", "创建时间")
                .build();

        try (OutputStreamWriter writer = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8);
             CSVPrinter csvPrinter = new CSVPrinter(writer, csvFormat)) {
            for (Property property : properties) {
                csvPrinter.printRecord(
                        property.getId(),
                        property.getTitle(),
                        property.getCity(),
                        property.getAddress(),
                        property.getPricePerNight(),
                        property.getOwnerId(),
                        getPropertyStatusText(property.getStatus()),
                        property.getCreatedAt()
                );
            }
        }
    }

    /**
     * 导出订单数据为 CSV
     */
    public void exportBookingsToCsv(HttpServletResponse response, String status, LocalDateTime startDate, LocalDateTime endDate) throws IOException {
        List<Booking> bookings = bookingMapper.selectAllForExport(status, startDate, endDate);

        response.setContentType("text/csv;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        String fileName = URLEncoder.encode("订单数据_" + getCurrentTime(), StandardCharsets.UTF_8).replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".csv");

        // 添加 BOM
        response.getOutputStream().write(0xEF);
        response.getOutputStream().write(0xBB);
        response.getOutputStream().write(0xBF);

        CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                .setHeader("订单ID", "房源ID", "租客ID", "入住日期", "离店日期", "总金额", "状态", "创建时间")
                .build();

        try (OutputStreamWriter writer = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8);
             CSVPrinter csvPrinter = new CSVPrinter(writer, csvFormat)) {
            for (Booking booking : bookings) {
                csvPrinter.printRecord(
                        booking.getId(),
                        booking.getPropertyId(),
                        booking.getGuestId(),
                        booking.getCheckIn(),
                        booking.getCheckOut(),
                        booking.getTotalAmount(),
                        booking.getStatus(),
                        booking.getCreatedAt()
                );
            }
        }
    }

    // ==================== 导出 VO 类 ====================

    @Data
    public static class UserExportVO {
        private Long id;
        private String username;
        private String phone;
        private String email;
        private String userType;
        private String status;
        private String createdAt;
    }

    @Data
    public static class PropertyExportVO {
        private Long id;
        private String title;
        private String city;
        private String address;
        private BigDecimal pricePerNight;
        private Long hostId;
        private String status;
        private String createdAt;
    }

    @Data
    public static class BookingExportVO {
        private Long id;
        private Long propertyId;
        private Long guestId;
        private String checkInDate;
        private String checkOutDate;
        private BigDecimal totalAmount;
        private String status;
        private String createdAt;
    }

    // ==================== 转换方法 ====================

    private List<UserExportVO> convertToUserExportVO(List<User> users) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return users.stream().map(user -> {
            UserExportVO vo = new UserExportVO();
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setPhone(user.getPhone());
            vo.setEmail(user.getEmail());
            vo.setUserType(getUserTypeText(user.getUserType()));
            vo.setStatus(getStatusText(user.getStatus()));
            vo.setCreatedAt(user.getCreatedAt() != null ? user.getCreatedAt().format(formatter) : "");
            return vo;
        }).toList();
    }

    private List<PropertyExportVO> convertToPropertyExportVO(List<Property> properties) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return properties.stream().map(property -> {
            PropertyExportVO vo = new PropertyExportVO();
            vo.setId(property.getId());
            vo.setTitle(property.getTitle());
            vo.setCity(property.getCity());
            vo.setAddress(property.getAddress());
            vo.setPricePerNight(property.getPricePerNight());
            vo.setHostId(property.getOwnerId());
            vo.setStatus(getPropertyStatusText(property.getStatus()));
            vo.setCreatedAt(property.getCreatedAt() != null ? property.getCreatedAt().format(formatter) : "");
            return vo;
        }).toList();
    }

    private List<BookingExportVO> convertToBookingExportVO(List<Booking> bookings) {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return bookings.stream().map(booking -> {
            BookingExportVO vo = new BookingExportVO();
            vo.setId(booking.getId());
            vo.setPropertyId(booking.getPropertyId());
            vo.setGuestId(booking.getGuestId());
            vo.setCheckInDate(booking.getCheckIn() != null ? sdf.format(booking.getCheckIn()) : "");
            vo.setCheckOutDate(booking.getCheckOut() != null ? sdf.format(booking.getCheckOut()) : "");
            vo.setTotalAmount(booking.getTotalAmount());
            vo.setStatus(booking.getStatus() != null ? booking.getStatus().toString() : "");
            vo.setCreatedAt(booking.getCreatedAt() != null ? sdf.format(booking.getCreatedAt()) : "");
            return vo;
        }).toList();
    }

    // ==================== 辅助方法 ====================

    private String getUserTypeText(Integer userType) {
        if (userType == null) return "未知";
        return switch (userType) {
            case 1 -> "租客";
            case 2 -> "房东";
            case 3 -> "管理员";
            default -> "未知";
        };
    }

    private String getStatusText(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "禁用";
            case 1 -> "正常";
            default -> "未知";
        };
    }

    private String getPropertyStatusText(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "待审核";
            case 1 -> "已上架";
            case 2 -> "已下架";
            default -> "未知";
        };
    }

    private String getCurrentTime() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
    }
}
