package com.shiguang.waimai.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shiguang.waimai.common.BaseContext;
import com.shiguang.waimai.common.JwtUtil;
import com.shiguang.waimai.common.Result;
import com.shiguang.waimai.common.ResultCode;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

/**
 * 管理端登录拦截器
 *
 * 每个 /admin/** 请求进来，先在这里过一遍：
 *   1. 取出令牌（兼容 header 里的 token，或 Authorization: Bearer xxx）
 *   2. 用【管理端密钥】验签
 *   3. 验不过 → 直接写回 401，请求到此为止，Controller 不会被执行
 *   4. 验过了 → 把 id 写进 ThreadLocal，放行
 *   5. 请求结束 → 清理 ThreadLocal
 */
@Component
@RequiredArgsConstructor
public class AdminTokenInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 浏览器跨域时会先发 OPTIONS 预检请求，它不带令牌，直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("token");
        if (token == null) {
            token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
        }

        // 注意：这里用 parseAdminToken —— 用户端令牌拿到这里必然解析失败
        Claims claims = jwtUtil.parseAdminToken(token);
        if (claims == null) {
            writeUnauthorized(response);
            return false;
        }

        BaseContext.setCurrentId(((Number) claims.get("id")).longValue());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        BaseContext.clear();
    }

    private void writeUnauthorized(HttpServletResponse response) throws Exception {
        response.setStatus(200);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(ResultCode.UNAUTHORIZED)));
    }
}
