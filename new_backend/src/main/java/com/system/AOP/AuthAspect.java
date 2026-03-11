package com.system.AOP;

import com.system.entity.ResponseResult;
import com.system.entity.User;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.UserService; // 1. 导入 UserService
import com.system.utils.AuthUtils;     // 1. 导入 AuthUtils
import com.system.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Aspect
@Component
public class AuthAspect {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired // 2. 注入 UserService 用于查询用户实体
    private UserService userService;

    @Around("@annotation(com.system.annotation.RequireAuth)")
    public Object checkAuth(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            // 获取当前请求
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

            if (attributes == null) {
                return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "请求上下文为空");
            }

            HttpServletRequest request = attributes.getRequest();

            // 从请求头获取 token
            String authHeader = request.getHeader("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseResult.errorResult(
                        AppHttpCodeEnum.NO_OPERATOR_AUTH, "未提供有效的认证令牌");
            }

            String token = authHeader.replace("Bearer ", "");

            // 解析和验证 token
            if (!jwtUtil.validateToken(token)) {
                return ResponseResult.errorResult(
                        AppHttpCodeEnum.NO_OPERATOR_AUTH, "无效或过期的认证令牌");
            }

            // 获取用户 ID (字符串)
            Long userIdStr = jwtUtil.getUserIdFromToken(token);
            if (userIdStr == null) {
                return ResponseResult.errorResult(
                        AppHttpCodeEnum.NO_OPERATOR_AUTH, "无法解析用户信息");
            }

            // 3. 【关键步骤】将字符串 ID 转为 Long 并查询数据库获取 User 实体
            Long userId = userIdStr;
            User user = userService.getById(userId);

            if (user == null) {
                return ResponseResult.errorResult(
                        AppHttpCodeEnum.NO_OPERATOR_AUTH, "用户不存在");
            }

            // 4. 【核心修复】将 User 对象存入 ThreadLocal，供 Service 层使用
            AuthUtils.setCurrentUser(user);

            // 获取角色 (可选，用于日志或后续逻辑)
            String userRole = jwtUtil.getRoleFromToken(token);
            log.info("用户认证通过：userId={}, role={}", userId, userRole);

            // 继续执行原方法 (此时 Service 层可以正确获取到当前用户)
            return joinPoint.proceed();

        } catch (NumberFormatException e) {
            log.error("用户 ID 格式错误", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.NO_OPERATOR_AUTH, "用户 ID 格式错误");
        } catch (Exception e) {
            log.error("权限校验失败", e);
            return ResponseResult.errorResult(
                    AppHttpCodeEnum.NO_OPERATOR_AUTH, "权限校验失败：" + e.getMessage());
        } finally {
            // 5. 【可选但推荐】清理 ThreadLocal
            // 注意：如果在 Filter 中清理，这里就不需要；如果只在 AOP 中管理，建议在 finally 中清理
            // 但通常建议在 Interceptor 的 afterCompletion 中统一清理，避免 AOP 嵌套问题。
            // 如果你的项目没有全局拦截器清理，请取消下面这行的注释：
            // AuthUtils.clear();
        }
    }
}