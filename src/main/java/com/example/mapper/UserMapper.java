package com.example.mapper;

import com.example.entity.User;
import org.apache.ibatis.annotations.Param;


/**
 * 用户 MyBatis Mapper
 *
 * 注意：本项目通过 @MapperScan(\"com.example.mapper\") 扫描 Mapper 接口，
 * 所以这里不再使用 @Mapper 注解，避免找不到 Mapper 类的编译错误。
 */
public interface UserMapper {

    /** 根据用户名查询用户 */
    User findByUsername(@Param("username") String username);

    /** 根据邮箱查询用户 */
    User findByEmail(@Param("email") String email);

    /** 根据手机号查询用户 */
    User findByPhone(@Param("phone") String phone);

    /** 统计用户名数量 */
    int countByUsername(@Param("username") String username);

    /** 统计邮箱数量 */
    int countByEmail(@Param("email") String email);

    /** 统计手机号数量 */
    int countByPhone(@Param("phone") String phone);

    /** 插入用户 */
    int insertUser(User user);
    
    /** 根据ID查询用户 */
    User findById(@Param("id") Long id);
    
    /** 更新用户信息 */
    int updateUser(User user);
}
