package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.system.dto.User.UserLoginDTO;
import com.system.entity.ResponseResult;
;
import com.system.entity.User;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.UserMapper;
import com.system.utils.JwtUtil;
import com.system.utils.Md5Util;
import com.system.utils.RedisCache;
import com.system.vo.UserInfoVo;
import com.system.vo.UserLoginVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

// UnifiedLoginService.java
@Service
@Slf4j
public class UnifiedLoginService {

    @Autowired
    private UserMapper userMapper;


    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisCache redisCache;

    public ResponseResult unifiedLogin(UserLoginDTO request) {
        String account = request.getAccount();
        String password = request.getPassword();
        if (account == null || password == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.LOGIN_ERROR);
        }

        String passwordHash = Md5Util.getMD5String(password);

        // 1️⃣ 先查管理员表（user）
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(User::getAccount, account);
        User user = userMapper.selectOne(userWrapper);

        if (user != null && passwordHash.equals(user.getPasswordHash())) {
            // ✅ 是管理员
            return buildSuccessResponse(
                    user.getId().toString(),
                    user.getAccount(),
                    user.getUsername(), // 注意：User 表用 username 作为姓名
                    user.getRole() != null ? user.getRole() : "admin", // 默认 admin
                    "user"
            );
        }

        return ResponseResult.errorResult(AppHttpCodeEnum.LOGIN_ERROR);
    }

    /**
     * 构建登录成功响应
     */
    private ResponseResult buildSuccessResponse(String userId, String account, String name, String role, String userType) {
        try {
            String jwt = jwtUtil.createToken(userId);

            // 构造 UserInfoVo（统一视图对象）
            UserInfoVo userInfoVo = new UserInfoVo();
            userInfoVo.setId(Long.valueOf(userId));
            userInfoVo.setAccount(account);
            userInfoVo.setUsername(name); // 前端统一叫 username
            userInfoVo.setRole(role);     // 👈 关键：返回角色

            // 可选：存入 Redis（带类型前缀区分？其实不需要，ID 全局唯一即可）
            redisCache.setCacheObject("login:" + userId, userInfoVo, 2, TimeUnit.HOURS);

            log.info("用户 {} ({}) 登录成功，角色: {}", account, userType, role);
            return ResponseResult.okResult(new UserLoginVo(jwt, userInfoVo));

        } catch (Exception e) {
            log.error("构建登录响应失败", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
}