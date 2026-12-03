package com.shiguang.waimai.common;

/**
 * 当前登录身份上下文（基于 ThreadLocal）
 *
 * 拦截器验签通过后，把用户 id 存到这里；业务层直接 BaseContext.getCurrentId() 取，
 * 不用把 id 作为参数一层层往下传，也就不会出现「某层漏传 id 查到了别人的数据」。
 *
 * 为什么必须 clear？
 *   Tomcat 用线程池复用线程，线程处理完 A 用户的请求会接着处理 B 用户的请求，
 *   不清理的话 B 就可能读到 A 的 id —— 这是最隐蔽的越权漏洞。
 */
public class BaseContext {

    private static final ThreadLocal<Long> CURRENT_ID = new ThreadLocal<>();

    public static void setCurrentId(Long id) {
        CURRENT_ID.set(id);
    }

    public static Long getCurrentId() {
        return CURRENT_ID.get();
    }

    public static void clear() {
        CURRENT_ID.remove();
    }
}
