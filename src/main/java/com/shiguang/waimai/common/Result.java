package com.shiguang.waimai.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果
 *
 * code 的取值见 {@link ResultCode}，前端只需要判断 code：
 *   200  成功
 *   400  空用户名
 *   4001 密码错误
 *   401  未登录 / 登录已失效
 *   500  其它业务失败 / 系统异常
 */
@Data
public class Result<T> implements Serializable {

    private Integer code;
    private String msg;
    private T data;

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        return success(ResultCode.SUCCESS.getMsg(), data);
    }

    public static <T> Result<T> success(String msg, T data) {
        Result<T> r = new Result<>();
        r.code = ResultCode.SUCCESS.getCode();
        r.msg = msg;
        r.data = data;
        return r;
    }

    public static <T> Result<T> error(String msg) {
        return error(ResultCode.ERROR, msg);
    }

    public static <T> Result<T> error(ResultCode resultCode) {
        return error(resultCode, resultCode.getMsg());
    }

    public static <T> Result<T> error(ResultCode resultCode, String msg) {
        return error(resultCode.getCode(), msg);
    }

    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> r = new Result<>();
        r.code = code;
        r.msg = msg;
        return r;
    }
}
