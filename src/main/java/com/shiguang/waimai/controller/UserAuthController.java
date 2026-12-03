package com.shiguang.waimai.controller;

import com.shiguang.waimai.common.BaseContext;
import com.shiguang.waimai.common.Result;
import com.shiguang.waimai.dto.UserLoginDTO;
import com.shiguang.waimai.entity.User;
import com.shiguang.waimai.service.UserAuthService;
import com.shiguang.waimai.vo.UserLoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端认证接口（手机号 + 验证码，首次登录自动注册）
 */
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserAuthController {

    private final UserAuthService userAuthService;

    /**
     * 发送验证码
     *
     * 验证码随机生成，通过日志打印到控制台模拟「发短信」。
     * 为方便本地演示，把验证码放进响应的 data 返回给前端，
     * 前端拿到后显示在验证码输入框下方（真实短信不会这么做）。
     */
    @PostMapping("/sendCode")
    public Result<String> sendCode(@RequestParam String phone) {
        String code = userAuthService.sendCode(phone);
        return Result.success("验证码已发送（本地演示）", code);
    }

    /**
     * 登录 / 注册
     *
     * 一个接口两件事：
     *   老用户 → 登录成功
     *   新用户 → 自动注册后登录成功（isNewUser = true）
     */
    @PostMapping("/login")
    public Result<UserLoginVO> login(@RequestBody @Valid UserLoginDTO dto) {
        UserLoginVO vo = userAuthService.login(dto);
        return Result.success(vo.getIsNewUser() ? "欢迎新用户，已自动注册" : "登录成功", vo);
    }

    /**
     * 查当前登录用户 —— 这个接口不在 excludePathPatterns 里，必须带令牌才能访问。
     */
    @GetMapping("/info")
    public Result<User> info() {
        return Result.success(userAuthService.getById(BaseContext.getCurrentId()));
    }
}
