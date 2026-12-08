package com.shiguang.waimai.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 管理端登录参数（DTO = Data Transfer Object，只负责接收请求参数）
 *
 * 为什么不直接用 Employee 接收？
 *   Employee 里有 id、role、status 等字段。用实体接参，等于允许前端传 role=ADMIN，
 *   有人就会尝试「登录时直接把自己设成管理员」。DTO 只暴露该暴露的字段。
 */
@Data
public class AdminLoginDTO {

    /**
     * 用户名这里不做 @NotBlank 校验 —— 「空用户名」需要返回专用业务码 400（ResultCode.EMPTY_USERNAME），
     * 由 EmployeeService 统一判断；参数校验只会走通用的失败码，无法区分场景。
     */
    private String username;

    @NotBlank(message = "请输入密码")
    private String password;
}
