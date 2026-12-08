package com.shiguang.waimai.common;

import lombok.Getter;

/**
 * 业务异常
 *
 * 用法：service 层发现业务规则不满足时，直接 throw：
 *   new BusinessException("验证码不正确")               —— 默认走 ResultCode.ERROR（500）
 *   new BusinessException(ResultCode.PASSWORD_ERROR)   —— 密码错误，code 4001
 *   new BusinessException(ResultCode.EMPTY_USERNAME)   —— 空用户名，code 400
 *
 * 不用写 try-catch —— 由 GlobalExceptionHandler 统一捕获，按携带的响应码转成 Result。
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 对应的响应码，决定返回给前端的 code */
    private final ResultCode resultCode;

    public BusinessException(String message) {
        this(ResultCode.ERROR, message);
    }

    public BusinessException(ResultCode resultCode) {
        this(resultCode, resultCode.getMsg());
    }

    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.resultCode = resultCode;
    }
}
