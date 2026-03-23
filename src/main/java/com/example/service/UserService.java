package com.example.service;

import com.example.dto.LoginRequest;
import com.example.dto.LoginResponse;
import com.example.dto.RegisterRequest;
import com.example.dto.UserUpdateRequest;
import com.example.entity.User;
import com.example.exception.BusinessException;
import com.example.mapper.UserMapper;
import com.example.security.CustomUserDetails;
import com.example.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 用户服务类
 */
@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    /**
     * 用户名格式验证：3-20位字母、数字、下划线
     */
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    
    /**
     * 邮箱格式验证
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");
    
    /**
     * 手机号格式验证：11位数字
     */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    
    /**
     * 用户注册（手机号+验证码 或 邮箱+验证码方式）
     */
    public User register(RegisterRequest request) {
        // 1. 验证手机号或邮箱（至少填写一个）
        boolean usePhone = request.getPhone() != null && !request.getPhone().trim().isEmpty();
        boolean useEmail = request.getEmail() != null && !request.getEmail().trim().isEmpty();

        if (!usePhone && !useEmail) {
            throw new BusinessException("手机号或邮箱至少填写一个");
        }

        // 2. 验证手机号（如果填写了）
        if (usePhone) {
            if (!PHONE_PATTERN.matcher(request.getPhone()).matches()) {
                throw new BusinessException("手机号格式不正确");
            }
            if (userMapper.countByPhone(request.getPhone()) > 0) {
                throw new BusinessException("手机号已被注册");
            }
        }

        // 3. 验证邮箱（如果填写了）
        if (useEmail) {
            if (!EMAIL_PATTERN.matcher(request.getEmail()).matches()) {
                throw new BusinessException("邮箱格式不正确");
            }
            if (userMapper.countByEmail(request.getEmail()) > 0) {
                throw new BusinessException("邮箱已被注册");
            }
        }

        // 4. 验证密码
        if (request.getPassword() == null || request.getPassword().length() < 6) {
            throw new BusinessException("密码长度至少6位");
        }

        // 5. 生成用户名（如果未提供）
        String username = request.getUsername();
        if (username == null || username.trim().isEmpty()) {
            // 优先使用邮箱前缀，否则使用手机号后8位
            if (useEmail) {
                String emailPrefix = request.getEmail().split("@")[0];
                username = "user_" + emailPrefix;
            } else {
                username = "user_" + request.getPhone().substring(3);
            }
        }

        // 6. 验证用户名格式
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new BusinessException("用户名格式不正确，应为3-20位字母、数字或下划线");
        }

        // 7. 检查用户名是否已存在
        if (userMapper.countByUsername(username) > 0) {
            // 如果生成的用户名已存在，添加随机数
            username = username + "_" + System.currentTimeMillis() % 10000;
        }

        // 8. 验证用户类型（只能注册为租客或房东，不能注册为管理员）
        Integer userType = request.getUserType() != null ? request.getUserType() : 1;
        if (userType != 1 && userType != 2) {
            throw new BusinessException("用户类型不正确，只能注册为租客或房东");
        }

        // 9. 创建用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setUserType(userType);
        user.setStatus(1); // 正常状态

        // 设置默认头像（使用DiceBear API生成基于用户名的唯一头像）
        user.setAvatar("https://api.dicebear.com/7.x/avataaars/svg?seed=" + username);

        // 性别、创建时间等由数据库默认或其他逻辑处理

        // 保存用户（MyBatis）
        int rows = userMapper.insertUser(user);
        if (rows <= 0 || user.getId() == null) {
            throw new BusinessException("用户注册失败，请稍后重试");
        }

        return user;
    }
    
    /**
     * 用户登录：委托给 AuthenticationManager（UserDetailsService + 密码校验 + 启用状态），
     * 避免与 JWT 过滤器侧校验逻辑重复。
     */
    public LoginResponse login(LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            throw new BusinessException("用户名不能为空");
        }
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            throw new BusinessException("密码不能为空");
        }
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername().trim(),
                            request.getPassword()
                    )
            );
            CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
            User user = userDetails.getUser();
            String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getUserType());
            LoginResponse response = new LoginResponse();
            response.setToken(token);
            response.setUserId(user.getId());
            response.setUsername(user.getUsername());
            response.setUserType(user.getUserType());
            response.setEmail(user.getEmail());
            response.setPhone(user.getPhone());
            return response;
        } catch (BadCredentialsException e) {
            throw new BusinessException("用户名或密码错误");
        } catch (DisabledException e) {
            throw new BusinessException("用户账号已被禁用或待审核");
        }
    }
    
    /**
     * 根据ID获取用户信息
     */
    public User getUserById(Long userId) {
        return userMapper.findById(userId);
    }
    
    /**
     * 根据用户名获取用户信息
     */
    public User getUserByUsername(String username) {
        return userMapper.findByUsername(username);
    }
    
    /**
     * 更新用户信息
     */
    public User updateUserInfo(Long userId, UserUpdateRequest request) {
        // 1. 获取当前用户
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 2. 验证邮箱格式（如果提供了邮箱）
        if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
            if (!EMAIL_PATTERN.matcher(request.getEmail()).matches()) {
                throw new BusinessException("邮箱格式不正确");
            }
            // 检查邮箱是否被其他用户使用
            User existingUser = userMapper.findByEmail(request.getEmail());
            if (existingUser != null && !existingUser.getId().equals(userId)) {
                throw new BusinessException("邮箱已被其他用户使用");
            }
        }
        
        // 3. 验证手机号格式（如果提供了手机号）
        if (request.getPhone() != null && !request.getPhone().trim().isEmpty()) {
            if (!PHONE_PATTERN.matcher(request.getPhone()).matches()) {
                throw new BusinessException("手机号格式不正确");
            }
            // 检查手机号是否被其他用户使用
            User existingUser = userMapper.findByPhone(request.getPhone());
            if (existingUser != null && !existingUser.getId().equals(userId)) {
                throw new BusinessException("手机号已被其他用户使用");
            }
        }
        
        // 4. 更新用户信息
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getRealName() != null) {
            user.setRealName(request.getRealName());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getBirthday() != null && !request.getBirthday().trim().isEmpty()) {
            try {
                user.setBirthday(java.time.LocalDate.parse(request.getBirthday()));
            } catch (Exception e) {
                throw new BusinessException("生日格式不正确，请使用YYYY-MM-DD格式");
            }
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        
        // 5. 保存更新
        int rows = userMapper.updateUser(user);
        if (rows <= 0) {
            throw new BusinessException("更新用户信息失败");
        }
        
        // 6. 返回更新后的用户信息
        return userMapper.findById(userId);
    }
    
    /**
     * 获取所有管理员用户
     */
    public List<User> getAdmins() {
        return userMapper.findAdmins();
    }

    // ==================== 数据管理功能（管理员）====================

    /**
     * 获取用户列表（用于管理员数据管理）
     */
    public List<User> getUserListForAdmin(Integer userType, Integer status) {
        return userMapper.selectAllForExport(userType, status);
    }

    /**
     * 更新用户状态（启用/禁用）
     */
    public void updateUserStatus(Long userId, Integer status) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getUserType() != null && user.getUserType() == 3) {
            throw new BusinessException("不能修改管理员账号状态");
        }
        user.setStatus(status);
        int rows = userMapper.updateUser(user);
        if (rows <= 0) {
            throw new BusinessException("更新用户状态失败");
        }
    }

    /**
     * 批量更新用户状态
     */
    public void batchUpdateUserStatus(List<Long> userIds, Integer status) {
        if (userIds == null || userIds.isEmpty()) {
            throw new BusinessException("用户ID列表不能为空");
        }
        for (Long userId : userIds) {
            updateUserStatus(userId, status);
        }
    }
}

