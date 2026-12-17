package com.shiguang.waimai.controller;

import com.shiguang.waimai.common.Result;
import com.shiguang.waimai.dto.EmployeeStatusDTO;
import com.shiguang.waimai.entity.Employee;
import com.shiguang.waimai.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 管理端账号创建接口
 *
 * 这就是管理端的「注册」入口：由已登录的管理员在后台新增一个员工账号。
 * 管理端不允许自己注册自己，只能由已有管理员开通。
 * 这个接口需要令牌（不在 excludePathPatterns 里）。
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * 新增员工账号
     *
     * 请求体示例：
     * {
     *   "username": "wangwu",
     *   "password": "123456",
     *   "name": "王五",
     *   "phone": "13800000002",
     *   "role": "EMPLOYEE"
     * }
     */
    @PostMapping("/employee")
    public Result<Void> save(@RequestBody Employee employee) {
        employeeService.save(employee);
        return Result.success("账号创建成功", null);
    }

    /**
     * 按编号查询员工账号
     */
    @GetMapping("/employee/{id}")
    public Result<Employee> getById(@PathVariable Long id) {
        Employee employee = employeeService.getById(id);
        return Result.success(employee);
    }

    /**
     * 员工列表查询
     *
     * name   —— 姓名模糊匹配（可选，非必传）
     * status —— 状态等值查询（可选，非必传）
     *
     * 四种场景：
     *   都不传 → 查询全部员工
     *   只传 name → 按姓名模糊匹配
     *   只传 status → 按状态等值查询
     *   都传 → 两个条件同时生效
     */
    @GetMapping("/employees")
    public Result<List<Employee>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        return Result.success(employeeService.list(name, status));
    }

    /**
     * 批量停用 / 启用员工账号
     *
     * 请求体示例（批量停用）：
     * {
     *   "ids": [2, 3, 4],
     *   "status": 0
     * }
     */
    @PutMapping("/employee/status")
    public Result<Void> updateStatusBatch(@RequestBody @Valid EmployeeStatusDTO dto) {
        employeeService.updateStatusBatch(dto.getIds(), dto.getStatus());
        return Result.success("操作成功", null);
    }


}

