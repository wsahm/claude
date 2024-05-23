package com.sunsheen.mom.base.source.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.sunsheen.mom.base.source.pojo.entity.User;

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

    private static final ThreadLocal<User> context = new ThreadLocal<>();
    private static final ThreadLocal<String> ipContext = ThreadLocal.withInitial(() -> "0.0.0.0");

    /**
     * 设置当前登录用户
     * <p>
     * 注：为避免方法被错误调用，此方法修饰符为default
     *
     * @see UserContextInterceptor#preHandle(HttpServletRequest, HttpServletResponse, Object)
     */
    static void setCurrentUser(User user) {
        context.set(user);
    }

    /**
     * 设置当前客户端IP
     * <p>
     * 注：为避免方法被错误调用，此方法修饰符为default
     *
     * @see UserContextInterceptor#preHandle(HttpServletRequest, HttpServletResponse, Object)
     */
    static void setCurrentIp(String ip) {
        ipContext.set(ip);
    }

    /**
     * 获取当前登录的用户
     *
     * @return 当前登录的用户，如果未登录，返回{@link Optional#empty()}
     * @see Optional
     */
    public static Optional<User> currentUser() {
        return Optional.ofNullable(context.get());
    }

    /**
     * 获取当前客户端Ip
     *
     * @return 客户端IP，默认返回0.0.0.0
     */
    public static String currentIp() {
        return ipContext.get();
    }

    /**
     * 清除当前用户信息和客户端IP
     * <p>
     * 注：为避免方法被错误调用，此方法修饰符为default
     *
     * @see UserContextInterceptor#afterCompletion(HttpServletRequest, HttpServletResponse, Object, Exception)
     */
    static void clear() {
        context.remove();
        ipContext.remove();
    }
}
