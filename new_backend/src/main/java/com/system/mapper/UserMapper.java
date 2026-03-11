package com.system.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.system.entity.User;
import org.apache.ibatis.annotations.Mapper;


/**
 * 用户表(Users)表数据库访问层
 *
 * @author makejava
 * @since 2025-01-19 13:58:17
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

}

