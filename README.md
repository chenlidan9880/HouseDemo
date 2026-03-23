# 民宿预约系统 - 注册登录功能

## 功能说明

已实现用户注册、登录功能，并集成JWT认证。

## 技术栈

- Spring Boot 3.5.9
- Spring Data JPA
- Spring Security
- JWT (jjwt 0.12.3)
- MySQL 8.0
- Lombok

## 数据库配置

- 数据库名：`homestay_db`
- 端口：`3306`
- 用户名：`root`
- 密码：`123456`

请确保数据库已创建，并且已创建 `users` 表。

## API接口

### 1. 用户注册

**接口地址：** `POST /api/auth/register`

**请求头：**
```
Content-Type: application/json
```

**请求体：**
```json
{
  "username": "testuser",
  "password": "123456",
  "email": "test@example.com",
  "phone": "13800138000",
  "userType": 1
}
```

**参数说明：**
- `username`：用户名（必填，3-20位字母、数字或下划线）
- `password`：密码（必填，至少6位）
- `email`：邮箱（可选）
- `phone`：手机号（可选，11位数字）
- `userType`：用户类型（可选，1-租客，2-房东，3-管理员，默认1）

**成功响应：**
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "phone": "13800138000",
    "userType": 1,
    "status": 1
  }
}
```

**错误响应：**
```json
{
  "code": 400,
  "message": "用户名已存在"
}
```

### 2. 用户登录

**接口地址：** `POST /api/auth/login`

**请求头：**
```
Content-Type: application/json
```

**请求体：**
```json
{
  "username": "testuser",
  "password": "123456"
}
```

**参数说明：**
- `username`：用户名（必填）
- `password`：密码（必填）

**成功响应：**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "userId": 1,
    "username": "testuser",
    "userType": 1,
    "email": "test@example.com",
    "phone": "13800138000"
  }
}
```

**错误响应：**
```json
{
  "code": 400,
  "message": "用户名或密码错误"
}
```

## 测试示例

### 使用Postman测试

1. **注册接口测试**
   - Method: POST
   - URL: http://localhost:8082/api/auth/register
   - Headers: Content-Type: application/json
   - Body:
     ```json
     {
       "username": "testuser",
       "password": "123456",
       "email": "test@example.com",
       "userType": 1
     }
     ```

2. **登录接口测试**
   - Method: POST
   - URL: http://localhost:8082/api/auth/login
   - Headers: Content-Type: application/json
   - Body:
     ```json
     {
       "username": "testuser",
       "password": "123456"
     }
     ```

### 使用curl测试

**注册：**
```bash
curl -X POST http://localhost:8082/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456",
    "email": "test@example.com",
    "userType": 1
  }'
```

**登录：**
```bash
curl -X POST http://localhost:8082/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456"
  }'
```

## JWT Token使用

登录成功后，响应中会返回 `token` 字段。后续需要认证的接口，需要在请求头中携带该token：

```
Authorization: Bearer {token}
```

例如：
```
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
```

## 项目结构

```
src/main/java/com/example/
├── config/
│   └── SecurityConfig.java          # Spring Security配置
├── controller/
│   ├── AuthController.java          # 认证控制器（注册、登录）
│   └── GlobalExceptionHandler.java  # 全局异常处理
├── dto/
│   ├── ApiResponse.java             # 统一响应类
│   ├── LoginRequest.java            # 登录请求DTO
│   ├── LoginResponse.java           # 登录响应DTO
│   └── RegisterRequest.java         # 注册请求DTO
├── entity/
│   └── User.java                    # 用户实体类
├── exception/
│   └── BusinessException.java       # 业务异常类
├── repository/
│   └── UserRepository.java         # 用户数据访问接口
├── service/
│   └── UserService.java             # 用户服务类
└── util/
    └── JwtUtil.java                 # JWT工具类
```

## 环境配置

### 1. 数据库配置
请确保 `application.properties` 中的数据库配置正确。

### 2. 阿里云 OSS 配置（使用 .env 文件）

为了安全地管理敏感信息（如 AccessKey），项目使用 `.env` 文件来存储配置，该文件不会被提交到 Git。

**配置步骤：**

1. 在项目根目录（`houseDemo/`）下创建 `.env` 文件
2. 复制 `.env.example` 文件的内容到 `.env` 文件
3. 填入您的实际配置值：

```env
# 阿里云 OSS 配置
ALIYUN_OSS_ENDPOINT=oss-cn-shenzhen.aliyuncs.com
ALIYUN_OSS_BUCKET_NAME=house-demo-images
ALIYUN_OSS_ACCESS_KEY_ID=your-access-key-id
ALIYUN_OSS_ACCESS_KEY_SECRET=your-access-key-secret
ALIYUN_OSS_DIR=houses/
```

**重要提示：**
- `.env` 文件已添加到 `.gitignore`，不会被提交到 Git
- `.env.example` 文件是模板文件，可以提交到 Git
- 请勿将包含真实密钥的 `.env` 文件提交到代码仓库

## 注意事项

1. **数据库配置**：请确保 `application.properties` 中的数据库配置正确
2. **JWT密钥**：生产环境请修改 `jwt.secret` 配置
3. **密码加密**：使用BCrypt加密，安全性高
4. **跨域配置**：已配置允许所有来源，生产环境请限制
5. **用户状态**：注册后用户状态默认为1（正常），可设置为3（待审核）
6. **OSS配置**：必须创建 `.env` 文件并配置阿里云 OSS 的 AccessKey，否则文件上传功能将无法使用

## 下一步开发建议

1. 创建JWT认证过滤器，用于验证token
2. 实现用户信息查询接口（需要认证）
3. 实现用户信息修改接口
4. 添加权限控制（基于用户类型）


















