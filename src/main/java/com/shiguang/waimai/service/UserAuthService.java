package com.shiguang.waimai.service;

import com.shiguang.waimai.common.BusinessException;
import com.shiguang.waimai.common.JwtUtil;
import com.shiguang.waimai.dto.UserLoginDTO;
import com.shiguang.waimai.entity.User;
import com.shiguang.waimai.mapper.UserMapper;
import com.shiguang.waimai.vo.UserLoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用户端登录：手机号 + 短信验证码
 *
 * 这个类把「注册」和「登录」合并成了同一个方法：
 *   手机号 + 验证码的方式里，「能不能证明这个手机号是你的」这一步，
 *   登录和注册是完全一样的。既然已经验证过了，就没必要再让用户填一次表单。
 *
 * 流程：验证码对不对 → 按手机号查人 → 查不到就插入 → 签发令牌
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserAuthService {

    /** 验证码有效期 5 分钟（毫秒） */
    private static final long CODE_EXPIRE_MS = 5 * 60 * 1000L;

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    /** 内存里暂存「手机号 → 验证码」，真实项目应放 Redis 并做发送频率限制 */
    private final Map<String, SmsCode> codeStore = new ConcurrentHashMap<>();

    /**
     * 发送验证码
     *
     * 真实项目这里应该：
     *   1. 生成 6 位随机数
     *   2. 调用短信服务商接口发出去
     *   3. 存进 Redis，设 5 分钟过期
     *   4. 做频率限制（同一手机号 60 秒一次、一天 10 次）
     *
     * 这里为了教学演示：生成随机验证码，打印到控制台模拟「发出短信」。
     * 同时把验证码作为返回值交给前端，让登录页在验证码输入框下方
     * 直接显示「本地演示验证码 XXXXXX」（真实短信不会通过接口返回）。
     */
    public String sendCode(String phone) {
        if (phone == null || !phone.matches("^1[3-9]\\d{9}$")) {
            throw new BusinessException("手机号格式不正确");
        }
        // ★ 生成 6 位随机验证码（%06d 保证不足 6 位时补前导零，例如 4713 → 004713）
        String code = String.format("%06d", new Random().nextInt(1000000));
        codeStore.put(phone, new SmsCode(code, System.currentTimeMillis() + CODE_EXPIRE_MS));
        log.info("【模拟短信】手机号 {} 的验证码为：{}（5 分钟内有效）", phone, code);
        return code;
    }

    /**
     * 登录 / 注册
     */
    public UserLoginVO login(UserLoginDTO dto) {
        // ① 校验验证码：先查内存里有没有，再比对不对、过没过期
        SmsCode sms = codeStore.get(dto.getPhone());
        if (sms == null || sms.isExpired()) {
            throw new BusinessException("验证码已失效，请重新获取");
        }
        if (!sms.code.equals(dto.getCode())) {
            throw new BusinessException("验证码不正确");
        }
        // 验证码一次性使用，用完即删，防止重复用同一个验证码登录
        codeStore.remove(dto.getPhone());

        // ② 按手机号查人
        User user = userMapper.getByPhone(dto.getPhone());
        boolean isNew = false;

        // ③ 查不到 —— 这就是新用户，就地完成注册
        if (user == null) {
            user = new User();
            user.setPhone(dto.getPhone());
            // 昵称自动生成：食光用户 + 手机后四位，例如「食光用户1111」
            user.setName("食光用户" + dto.getPhone().substring(7));
            userMapper.insert(user);
            isNew = true;
        }

        // ④ 签发用户端令牌（用 user-secret，管理端接口验不过）
        String token = jwtUtil.createUserToken(user.getId());
        return new UserLoginVO(token, user.getId(), user.getPhone(), user.getName(), isNew);
    }

    public User getById(Long id) {
        return userMapper.getById(id);
    }

    /** 内存中的验证码条目 */
    private static class SmsCode {
        private final String code;
        private final long expireAt;

        SmsCode(String code, long expireAt) {
            this.code = code;
            this.expireAt = expireAt;
        }

        boolean isExpired() {
            return System.currentTimeMillis() > expireAt;
        }
    }
}
