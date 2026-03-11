package com.system.service;

import com.system.dto.User.*;
import com.system.entity.ResponseResult;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.entity.User;


/**
 * 用户表(Users)表服务接口
 *
 * @author makejava
 * @since 2025-01-19 13:58:19
 */
public interface UserService extends IService<User> {

    ResponseResult register(String username, String nickname, String password);

    ResponseResult login(UserLoginDTO request);

    ResponseResult updateInfo(UserUpdateDTO request);

    ResponseResult changePassword( UserChangePwdDTO request);

    ResponseResult getUserList(UserListDTO userListDTO);

    ResponseResult addUser(AddUserDTO addUserDTO);

    ResponseResult updateUser(UpdateUserDTO updateUserDTO);
}

