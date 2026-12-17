package com.shiguang.waimai.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理
 *
 * 三种异常在这里被「翻译」成统一的 Result：
 *   1. BusinessException        —— 业务规则不满足（验证码错、密码错、账号禁用）
 *   2. 参数校验异常              —— @Valid 不通过（手机号格式不对、字段为空）
 *   3. DuplicateKeyException    —— 数据库唯一索引冲突（并发注册同一手机号）
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 业务异常：按异常携带的响应码返回（空用户名 400、密码错 4001、其余 500） */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusiness(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.error(e.getResultCode(), e.getMessage());
    }

    /** 参数校验失败：取出第一条校验消息，比如「手机号格式不正确」 */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public Result<Void> handleValid(Exception e) {
        String msg = "参数校验失败";
        if (e instanceof MethodArgumentNotValidException ex && ex.getBindingResult().getFieldError() != null) {
            msg = ex.getBindingResult().getFieldError().getDefaultMessage();
        } else if (e instanceof BindException ex && ex.getFieldError() != null) {
            msg = ex.getFieldError().getDefaultMessage();
        }
        return Result.error(msg);
    }

    /** 唯一索引冲突：并发注册同一手机号时，第二条 insert 会走到这里 */
    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Void> handleDuplicate(DuplicateKeyException e) {
        log.warn("唯一约束冲突: {}", e.getMessage());
        return Result.error("该手机号已注册，请直接登录");
    }

    /** 兜底：任何没预料到的异常。getMessage() 可能为 null（如 NPE），此时回退到异常类名，避免响应里出现难懂的 "null" */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleOther(Exception e) {
        log.error("系统异常", e);
        String detail = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
        return Result.error("服务器开小差了：" + detail);
    }
}
