package com.shiguang.waimai.common;

import lombok.Getter;

/**
 * 统一响应码枚举
 *
 * 全项目通用，前端只判断 code 一个字段：
 *   200  成功
 *   400  空用户名
 *   4001 密码错误
 *   401  未登录 / 登录已失效
 *   500  其它业务失败 / 系统异常
 */
@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    EMPTY_USERNAME(400, "用户名不能为空"),
    PASSWORD_ERROR(4001, "密码错误"),
    UNAUTHORIZED(401, "登录已失效，请重新登录"),
    ERROR(500, "操作失败");

    private final Integer code;
    private final String msg;

    ResultCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
