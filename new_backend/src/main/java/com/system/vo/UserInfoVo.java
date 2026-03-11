package com.system.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户表(Users)表实体类
 *
 * @author makejava
 * @since 2025-01-19 13:58:19
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoVo {
    private Long id;
    //用户名（唯一）
    private String username;
    //用户昵称（可选）
    private String account;
    //邮箱地址（可选）
    private String email;

    private String address;
    //头像URL
    private String avatar;
    private String role;

}

