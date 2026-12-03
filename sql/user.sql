-- =====================================================
-- 食光外卖 - 数据库初始化脚本（注册登录模块）
-- 建库建表 + 演示账号，用 Navicat 或命令行执行一次即可
-- =====================================================

-- 1. 创建数据库（已存在则忽略）
CREATE DATABASE IF NOT EXISTS `shiguang_waimai`
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_general_ci;

-- 2. 切换到该数据库
USE `shiguang_waimai`;

-- 3. 删除旧表（方便重复执行，生产环境请谨慎）
DROP TABLE IF EXISTS `employee`;
DROP TABLE IF EXISTS `user`;

-- 4. 管理端员工账号（用户名 + 密码登录）
CREATE TABLE `employee` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`    VARCHAR(32)  NOT NULL                COMMENT '登录账号',
    `password`    VARCHAR(100) NOT NULL                COMMENT '密码（BCrypt 哈希）',
    `name`        VARCHAR(32)  NOT NULL                COMMENT '姓名',
    `phone`       VARCHAR(20)  DEFAULT NULL            COMMENT '手机号',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'EMPLOYEE' COMMENT '角色：ADMIN 超级管理员 / EMPLOYEE 普通员工',
    `status`      TINYINT      NOT NULL DEFAULT 1      COMMENT '状态：1 启用 0 禁用',
    `create_time` DATETIME     DEFAULT NULL,
    `update_time` DATETIME     DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_employee_username` (`username`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COMMENT = '管理端员工账号';

-- 5. 用户端用户（手机号 + 验证码登录）
CREATE TABLE `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `phone`       VARCHAR(20)  NOT NULL                COMMENT '手机号',
    `name`        VARCHAR(32)  DEFAULT NULL            COMMENT '昵称',
    `avatar`      VARCHAR(255) DEFAULT NULL            COMMENT '头像',
    `create_time` DATETIME     DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_phone` (`phone`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COMMENT = '用户表';

-- 6. 演示管理端账号（密码都是 123456，下面这串是它的 BCrypt 哈希）
INSERT INTO `employee` (`username`, `password`, `name`, `phone`, `role`, `status`, `create_time`, `update_time`)
VALUES ('admin',    '$2a$10$sYWRqiynSNyM.w9EYZMxqOBMDKKLMe6hlm5r.rXtT8XOAyH5okdG.', '超级管理员', '13800000000', 'ADMIN',    1, NOW(), NOW()),
       ('manager',  '$2a$10$sYWRqiynSNyM.w9EYZMxqOBMDKKLMe6hlm5r.rXtT8XOAyH5okdG.', '门店店长',   '13800000001', 'EMPLOYEE', 1, NOW(), NOW()),
       ('disabled', '$2a$10$sYWRqiynSNyM.w9EYZMxqOBMDKKLMe6hlm5r.rXtT8XOAyH5okdG.', '已停用账号', '13800000009', 'EMPLOYEE', 0, NOW(), NOW());

-- 用户端不预置数据：首次用手机号登录会自动注册
