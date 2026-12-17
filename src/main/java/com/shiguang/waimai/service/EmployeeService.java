package com.shiguang.waimai.service;

import com.shiguang.waimai.common.BusinessException;
import com.shiguang.waimai.common.JwtUtil;
import com.shiguang.waimai.common.ResultCode;
import com.shiguang.waimai.dto.AdminLoginDTO;
import com.shiguang.waimai.dto.PasswordDTO;
import com.shiguang.waimai.entity.Employee;
import com.shiguang.waimai.mapper.EmployeeMapper;
import com.shiguang.waimai.vo.AdminLoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 管理端账号业务：登录、新增账号、改密码
 *
 * 登录在教程的四道关卡基础上，额外加了「登录失败次数限制」：
 *   同一账号 15 分钟内连续失败 5 次 → 账号锁定 15 分钟。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    /** 新增账号时的默认密码 */
    private static final String DEFAULT_PASSWORD = "123456";

    /** 登录失败限制：15 分钟内最多 5 次，超了锁定 15 分钟 */
    private static final int MAX_FAIL = 5;
    private static final long WINDOW_MS = 15 * 60 * 1000L;
    private static final long FREEZE_MS = 15 * 60 * 1000L;

    private final EmployeeMapper employeeMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    /** 每个账号的失败时间戳（滑动窗口），key = username */
    private final Map<String, Deque<Long>> failWindow = new ConcurrentHashMap<>();

    /** 锁定截止时间（毫秒），key = username */
    private final Map<String, Long> frozenUntil = new ConcurrentHashMap<>();

    /**
     * 登录：账号存在 → 密码正确 → 状态正常 → 签发令牌，外加「失败次数限制」这道前置关卡
     *
     * 关键失败对应的响应码（见 {@link ResultCode}）：
     *   空用户名 → 400；密码错误 → 4001；账号不存在 / 被禁用 / 被锁定 → 500（通用失败）
     */
    public AdminLoginVO login(AdminLoginDTO dto) {
        // 空用户名单独处理：返回业务码 400，方便前端把提示聚焦到用户名输入框
        String username = dto.getUsername() == null ? null : dto.getUsername().trim();
        if (!StringUtils.hasText(username)) {
            throw new BusinessException(ResultCode.EMPTY_USERNAME);
        }
        long now = System.currentTimeMillis();

        // ① 锁定检查：如果账号正处于锁定期，直接拒绝，不往下走
        Long freezeEnd = frozenUntil.get(username);
        if (freezeEnd != null) {
            if (freezeEnd > now) {
                long leftMin = (freezeEnd - now) / 60000 + 1;
                throw new BusinessException("账号已锁定，请 " + leftMin + " 分钟后再试");
            }
            // 锁定期已过，自动解锁
            frozenUntil.remove(username);
        }

        // ② 查账号
        Employee employee = employeeMapper.getByUsername(username);
        if (employee == null) {
            throw new BusinessException("账号或密码错误");
        }

        // ③ 校验密码
        if (!passwordEncoder.matches(dto.getPassword(), employee.getPassword())) {
            boolean justFrozen = recordFail(username, now);
            if (justFrozen) {
                throw new BusinessException("密码连续错误 " + MAX_FAIL + " 次，账号已锁定 15 分钟");
            }
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        // ④ 校验状态：密码对了，但账号可能已被管理员停用
        if (employee.getStatus() != null && employee.getStatus() == 0) {
            throw new BusinessException("该账号已被禁用，请联系管理员");
        }

        // 登录成功：清空该账号的失败记录
        failWindow.remove(username);
        frozenUntil.remove(username);

        // ⑤ 签发令牌
        String token = jwtUtil.createAdminToken(employee.getId(), employee.getUsername(), employee.getName());
        return new AdminLoginVO(token, employee.getId(), employee.getUsername(), employee.getName(), employee.getRole());
    }

    /**
     * 记录一次失败。返回 true 表示这次失败刚好触发锁定。
     *
     * 用滑动窗口判断「15 分钟内是否达到 5 次」：
     *   每次失败把时间戳塞进队列，并踢掉 15 分钟之前的老记录；
     *   队列长度达到上限就锁定，同时清空队列（解锁后从零开始计）。
     */
    private boolean recordFail(String username, long now) {
        Deque<Long> times = failWindow.computeIfAbsent(username, k -> new ArrayDeque<>());
        synchronized (times) {
            times.addLast(now);
            while (!times.isEmpty() && now - times.peekFirst() > WINDOW_MS) {
                times.pollFirst();
            }
            if (times.size() >= MAX_FAIL) {
                frozenUntil.put(username, now + FREEZE_MS);
                failWindow.remove(username);
                log.warn("账号 {} 15 分钟内失败 {} 次，已锁定 15 分钟", username, MAX_FAIL);
                return true;
            }
        }
        return false;
    }

    /** 查当前登录人。返回前把密码哈希抹掉，避免跟着响应泄露出去 */
    public Employee getById(Long id) {
        Employee e = employeeMapper.getById(id);
        if (e != null) {
            e.setPassword(null);
        }
        return e;
    }

    /**
     * 员工列表查询：name 模糊匹配 + status 等值匹配，两个条件都可选。
     * name 先去掉首尾空白再查询；返回前同样抹掉密码哈希。
     */
    public List<Employee> list(String name, Integer status) {
        String trimmedName = name == null ? null : name.trim();
        List<Employee> list = employeeMapper.list(trimmedName, status);
        for (Employee e : list) {
            e.setPassword(null);
        }
        return list;
    }

    /**
     * 批量修改账号状态：停用（status=0）/ 启用（status=1）
     *
     * 前端勾选多行后点「批量停用」，把选中 id 一次性提交。
     * ids 非空由参数校验兜底，这里只校验状态值是否合法。
     */
    public void updateStatusBatch(List<Long> ids, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值不合法");
        }
        employeeMapper.updateStatusBatch(ids, status);
    }

    /**
     * 新增账号（管理端的「注册」）
     *
     * 三个关键动作：查重 → BCrypt 加密 → 数据库唯一索引兜底
     */
    public void save(Employee employee) {
        if (!StringUtils.hasText(employee.getUsername())) {
            throw new BusinessException("请输入登录账号");
        }
        if (!StringUtils.hasText(employee.getName())) {
            throw new BusinessException("请输入姓名");
        }
        if (employeeMapper.countByUsername(employee.getUsername().trim(), null) > 0) {
            throw new BusinessException("账号已存在，请更换");
        }

        String raw = StringUtils.hasText(employee.getPassword()) ? employee.getPassword() : DEFAULT_PASSWORD;

        employee.setUsername(employee.getUsername().trim());
        // ★ 核心：明文 → BCrypt 哈希。同一个密码每次 encode 结果都不同（因为盐随机）
        employee.setPassword(passwordEncoder.encode(raw));
        employee.setRole(StringUtils.hasText(employee.getRole()) ? employee.getRole() : "EMPLOYEE");
        employee.setStatus(employee.getStatus() == null ? 1 : employee.getStatus());

        employeeMapper.insert(employee);
    }

    /**
     * 修改密码
     *
     * 必须先验原密码，否则令牌被盗后攻击者可以直接改密占号。
     */
    public void changePassword(Long id, PasswordDTO dto) {
        Employee employee = employeeMapper.getById(id);
        if (employee == null) {
            throw new BusinessException("账号不存在");
        }
        if (!passwordEncoder.matches(dto.getOldPassword(), employee.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (dto.getNewPassword().length() < 6) {
            throw new BusinessException("新密码至少 6 位");
        }

        Employee update = new Employee();
        update.setId(id);
        update.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        employeeMapper.update(update);
    }
}
