package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.dto.User.*;
import com.system.entity.ResponseResult;
import com.system.entity.User;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.UserMapper;
import com.system.service.UserService;
import com.system.utils.AuthUtils;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/user")
@Validated
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private UserMapper userMapper;

    /**
     * 获取当前登录用户的详细信息
     * 前端请求：GET /api/user/info (或 /user/info 取决于你的网关配置)
     */
    @GetMapping("/info") // 明确指定路径为 /info，对应前端的 url: '/user/info'
    @RequireAuth
    public ResponseResult getUserInfo() {
        try {
            // 1. 从 SecurityContext 或 Token 中获取当前登录用户的 ID
            // 注意：这里依赖于你的登录拦截器已经解析了 Token 并将用户信息放入了 SecurityContext
            Long userId = AuthUtils.getCurrentUserId();

            if (userId == null) {
                return ResponseResult.errorResult(401, "未登录或 Token 无效");
            }

            // 2. 调用 Service 层查询数据库
            User user = userService.getById(userId);

            if (user == null) {
                return ResponseResult.errorResult(404, "用户不存在");
            }

            // 3. 【重要】数据脱敏
            // 绝对不要把密码返回给前端！
            user.setPasswordHash(null);

            // 4. 返回成功结果
            // 假设你的 ResponseResult 有 ok(data) 方法
            return ResponseResult.okResult(user);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.errorResult(500, "获取用户信息失败：" + e.getMessage());
        }
    }
    //注册
    @PostMapping("/register")

    public ResponseResult register(@RequestBody UserRegisterDTO request) {
        return userService.register(request.getUsername(), request.getAccount(), request.getPassword());
    }

    //更新用户信息
    @PostMapping("/updateInfo")
    @RequireAuth
    public ResponseResult update(@RequestHeader("Authorization") String authHeader, @RequestBody UserUpdateDTO request) {
        try {
            return userService.updateInfo(request);
        } catch (Exception e) {
            log.error("出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    //修改密码
    @PostMapping("/changePassword")
    public ResponseResult changePassword(@RequestHeader("Authorization") String authHeader, @RequestBody @Valid UserChangePwdDTO request) {
        try {
            return userService.changePassword(request);
        } catch (Exception e) {
            log.error("出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    @PostMapping("/getUserList")
    @RequireAuth
    public ResponseResult getUserList(@RequestHeader("Authorization") String authHeader, @RequestBody UserListDTO userListDTO) {
        try {
            return userService.getUserList(userListDTO);
        } catch (Exception e) {
            log.error("获取订单列表出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }


    //新增订单
    @PostMapping("/addUser")
    @RequireAuth
    public ResponseResult addUser(@RequestHeader("Authorization") String authHeader, @RequestBody AddUserDTO addUserDTO) {
        try {
            return userService.addUser(addUserDTO);
        } catch (Exception e) {
            log.error("出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }

    //编辑订单
    @PatchMapping("/updateUser")
    @RequireAuth
    public ResponseResult updateUser(@RequestHeader("Authorization") String authHeader, @RequestBody UpdateUserDTO updateUserDTO) {

        try {
            return userService.updateUser(updateUserDTO);
        } catch (Exception e) {
            log.error("出错", e);
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR);
        }
    }
    @GetMapping("/list-simple")
    public ResponseResult getSimpleUserList() {
        List<User> users = userService.list();
        // 可以只返回必要字段，如 id, name, number
        return ResponseResult.okResult(users);
    }


}
