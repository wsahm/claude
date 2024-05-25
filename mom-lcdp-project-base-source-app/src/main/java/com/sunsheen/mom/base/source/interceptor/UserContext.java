package com.sunsheen.mom.base.source.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.sunsheen.mom.base.source.pojo.entity.User;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Optional;

/**
 * 用户上下文，用来获取当前线程的用户信息和IP地址，
 * 相关数据由{@link UserContextInterceptor}写入，
 * 在整个{@link HttpServletRequest}生命周期内都可以获取
 * <p>
 * 使用示例：
 * <p>
 * 1. 获取当登录的用户
 * <pre>
 *     public void anyMethod(){
 *         Optional<User> optional = UserContext.currentUser();
 *         if (optional.isEmpty()) {
 *             System.out.println("用户未登录！");
 *         }
 *         User user = optional.get();
 *         System.out.println("当前用户:" + user);
 *     }
 * </pre>
 * <p>
 * 2. 获取当前客户端的IP地址
 * <pre>
 *     public void anyMethod(){
 *         String ip = UserContext.currentIp();
 *         System.out.println("当前客户端Ip:"+ip);
 *     }
 * </pre>
 *
 * @author wangning
 * @see UserContextInterceptor
 * @see ThreadLocal
 */
public class UserContext {
    public static final InetAddress UNKNOWN_IP;

    static {
        try {
            UNKNOWN_IP = InetAddress.getByName("0.0.0.0");
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }
    }

    private static final ThreadLocal<User> USER = new ThreadLocal<>();
    private static final ThreadLocal<InetAddress> IP = ThreadLocal.withInitial(() -> UNKNOWN_IP);

    /**
     * 设置当前登录用户
     * <p>
     * 注：为避免方法被错误调用，此方法修饰符为default
     *
     * @see UserContextInterceptor#preHandle(HttpServletRequest, HttpServletResponse, Object)
     */
    static void setCurrent(User user) {
        USER.set(user);
    }

    /**
     * 设置当前客户端IP
     * <p>
     * 注：为避免方法被错误调用，此方法修饰符为default
     *
     * @see UserContextInterceptor#preHandle(HttpServletRequest, HttpServletResponse, Object)
     */
    static void setCurrent(InetAddress ip) {
        IP.set(ip);
    }

    /**
     * 获取当前登录的用户
     *
     * @return 当前登录的用户
     * @see Optional
     */
    public static Optional<User> currentUser() {
        return Optional.ofNullable(USER.get());
    }

    /**
     * 获取当前客户端IP
     *
     * @return 客户端IP，默认值{@link #UNKNOWN_IP 0.0.0.0}
     */
    public static InetAddress currentIP() {
        return IP.get();
    }

    /**
     * 清除当前用户信息和客户端IP
     * <p>
     * 注：为避免方法被错误调用，此方法修饰符为default
     *
     * @see UserContextInterceptor#afterCompletion(HttpServletRequest, HttpServletResponse, Object, Exception)
     */
    static void clear() {
        USER.remove();
        IP.remove();
    }
}
