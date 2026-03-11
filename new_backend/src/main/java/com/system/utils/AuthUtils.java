package com.system.utils;

import com.system.entity.User;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;

/**
 * 用户认证工具类
 * 用于在任何地方获取当前登录用户的信息
 */
@Component
public class AuthUtils {

    // 定义 ThreadLocal 存储用户信息
    // 注意：User 对象建议只存必要信息 (id, username, role)，避免占用过多内存
    private static final ThreadLocal<User> currentUserHolder = new ThreadLocal<>();

    /**
     * 设置当前用户 (通常在登录成功后的拦截器或过滤器中调用)
     */
    public static void setCurrentUser(User user) {
        currentUserHolder.set(user);
    }

    /**
     * 获取当前用户
     */
    public static User getCurrentUser() {
        return currentUserHolder.get();
    }

    /**
     * 获取当前用户ID
     */
    public static Long getCurrentUserId() {
        User user = currentUserHolder.get();
        return user != null ? user.getId() : null;
    }

    /**
     * 获取当前用户名
     */
    public static String getCurrentUsername() {
        User user = currentUserHolder.get();
        return user != null ? user.getUsername() : null;
    }

    /**
     * 清除当前用户 (必须在请求结束后调用，防止内存泄漏)
     * 通常在 Filter 的 finally 块或 HandlerInterceptor 的 afterCompletion 中调用
     */
    public static void clear() {
        currentUserHolder.remove();
    }

    /**
     * 判断当前用户是否登录
     */
    public static boolean isLogin() {
        return getCurrentUser() != null;
    }

    /**
     * 判断当前用户是否为管理员 (假设角色字段为 role)
     */
    public static boolean isAdmin() {
        User user = getCurrentUser();
        return user != null && "admin".equals(user.getRole());
    }
}