package com.system.vo;

import lombok.Data;

@Data
public class UserVo {
    private Long id;

    //用户名（唯一）
    private String username;
    //用户昵称（可选）
    private String account;
    //MD5加密后的密码
    private String passwordHash;
    //邮箱地址（可选）
    private String email;
    private String address;
    //头像URL
    private String avatar;
    private String role;
}
