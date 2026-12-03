package com.shiguang.waimai.controller;

import com.shiguang.waimai.common.BaseContext;
import com.shiguang.waimai.common.Result;
import com.shiguang.waimai.dto.AdminLoginDTO;
import com.shiguang.waimai.dto.PasswordDTO;
import com.shiguang.waimai.entity.Employee;
import com.shiguang.waimai.service.EmployeeService;
import com.shiguang.waimai.vo.AdminLoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理端认证接口
 *
 * Controller 的职责很薄：收参数 → 调 service → 包成 Result 返回。
 * 业务判断全部放在 service 里。
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final EmployeeService employeeService;

    /** 登录 */
    @PostMapping("/login")
    public Result<AdminLoginVO> login(@RequestBody @Valid AdminLoginDTO dto) {
        return Result.success("登录成功", employeeService.login(dto));
    }

    /**
     * 退出登录 —— JWT 方案下服务端不存会话状态，这里什么都不做，
     * 真正退出靠前端删掉 localStorage 里的令牌。
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }

    /** 查当前登录人 */
    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        Employee employee = employeeService.getById(BaseContext.getCurrentId());
        Map<String, Object> map = new HashMap<>();
        map.put("id", employee.getId());
        map.put("username", employee.getUsername());
        map.put("name", employee.getName());
        map.put("role", employee.getRole());
        map.put("phone", employee.getPhone());
        return Result.success(map);
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody @Valid PasswordDTO dto) {
        employeeService.changePassword(BaseContext.getCurrentId(), dto);
        return Result.success("密码修改成功，请重新登录", null);
    }
}
