package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户表(Users)表实体类
 *
 * @author makejava
 * @since 2025-01-19 13:58:19
 */
@SuppressWarnings("serial")
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("user")
public class User {
    //用户唯一标识@TableId
    @TableId(type = IdType.AUTO)  // MyBatis-Plus 识别 id 为自增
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
    //角色
    private String role;

}

