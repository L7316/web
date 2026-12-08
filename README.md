# 食光外卖 - 注册登录模块

基于 **Spring Boot 3 + MyBatis + MySQL + JWT + BCrypt** 实现的注册登录功能，参照「注册登录教学源码」改造，包含两套登录：

| 端 | 登录方式 | 说明 |
| --- | --- | --- |
| 管理端 | 用户名 + 密码 | BCrypt 密码哈希 + JWT 令牌，**15 分钟内失败 5 次锁定 15 分钟** |
| 用户端 | 手机号 + 验证码 | 验证码**随机生成**（发送后在验证码框下方显示「本地演示验证码」），首次登录自动注册 |

前端为原生 HTML + CSS + JavaScript，由 Spring Boot 静态资源托管。

## 技术栈

| 组件 | 版本 / 说明 |
| --- | --- |
| Spring Boot | 3.2.5 |
| JDK | 17（本机 JDK 21 可运行） |
| MyBatis | mybatis-spring-boot-starter 3.0.3 |
| MySQL | 8.0（驱动 mysql-connector-j） |
| JWT | jjwt 0.11.5 |
| 密码加密 | BCrypt（spring-security-crypto） |
| 前端 | 原生 HTML + CSS + JavaScript |

## 项目结构

```
shiguang-waimai
├── pom.xml                                   # Maven 依赖
├── api.http                                  # 接口测试文件（IDEA 可直接点 ▶）
├── sql/user.sql                              # 建库建表 SQL
└── src/main
    ├── java/com/shiguang/waimai
    │   ├── ShiguangWaimaiApplication.java    # 启动类
    │   ├── common/                           # Result、JwtUtil、BaseContext、异常处理
    │   ├── config/                           # 拦截器注册、BCrypt Bean、时间序列化
    │   ├── interceptor/                      # 管理端 / 用户端令牌校验
    │   ├── entity/                           # Employee、User
    │   ├── dto/                              # AdminLoginDTO、UserLoginDTO、PasswordDTO
    │   ├── vo/                               # AdminLoginVO、UserLoginVO
    │   ├── mapper/                           # EmployeeMapper、UserMapper
    │   ├── service/                          # EmployeeService、UserAuthService
    │   └── controller/                       # 管理端 / 用户端认证接口
    └── resources
        ├── application.yml                   # 数据库、JWT 密钥等配置
        ├── mapper/*.xml                      # MyBatis SQL
        └── static                            # login.html / register.html / css
```

## 快速开始（四步）

### 第 1 步：建库建表

用 Navicat 新建查询，执行 `sql/user.sql`（创建数据库 `shiguang_waimai`、`employee` 和 `user` 表，并插入演示账号）。

### 第 2 步：修改数据库配置

编辑 `src/main/resources/application.yml`，把 `username` / `password` 改成你自己的 MySQL 账号密码。

### 第 3 步：启动

IDEA 打开本项目根目录，运行 `ShiguangWaimaiApplication`。

### 第 4 步：访问

| 页面 / 接口 | 地址 |
| --- | --- |
| 管理端登录页 | http://localhost:8080/login.html |
| 用户端登录/注册页 | http://localhost:8080/register.html |
| 接口测试 | 用 IDEA 打开根目录的 `api.http` |

## 演示账号

| 端 | 账号 | 密码 | 说明 |
| --- | --- | --- | --- |
| 管理端 | `admin` | `123456` | 超级管理员 |
| 管理端 | `manager` | `123456` | 普通员工 |
| 管理端 | `disabled` | `123456` | 已停用账号（测试禁用分支） |
| 用户端 | 任意手机号 | 验证码 | 首次登录自动注册 |

## 本项目的两个增强点

1. **验证码随机化**：`UserAuthService.sendCode()` 生成 6 位随机数（保留前导零），存内存（5 分钟有效），打印到控制台模拟发短信，并把验证码返回给前端，在验证码输入框下方显示「本地演示验证码」。
2. **登录失败次数限制**：`EmployeeService` 用内存滑动窗口记录失败次数，**15 分钟内失败 5 次 → 账号锁定 15 分钟**，登录成功后清零。生产环境建议改用 Redis / 数据库持久化。

## 统一返回格式

```json
{ "code": 200, "msg": "提示信息", "data": {} }
```

- `code`：`200` 成功，`400` 空用户名，`4001` 密码错误，`401` 登录失效，`500` 其它业务失败 / 系统异常

## 常见问题

1. **启动报 `Access denied for user`**：数据库账号密码没改对。
2. **报 `Unknown database 'shiguang_waimai'`**：还没执行 `sql/user.sql`。
3. **端口被占用**：修改 `application.yml` 里的 `server.port`。
4. **验证码在哪看**：点击「获取验证码」后，验证码直接显示在验证码输入框下方（「本地演示验证码 XXXXXX」），同时也会打印在 IDEA 控制台（「【模拟短信】」开头）。
