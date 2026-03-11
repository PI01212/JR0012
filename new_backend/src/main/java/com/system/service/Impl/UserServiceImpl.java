package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.dto.User.*;
import com.system.entity.ResponseResult;
import com.system.entity.User;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.UserMapper;
import com.system.service.UserService;
import com.system.utils.BeanCopyUtils;
import com.system.utils.JwtUtil;
import com.system.utils.Md5Util;
import com.system.utils.RedisCache;
import com.system.vo.PageVo;
import com.system.vo.UserInfoVo;
import com.system.vo.UserLoginVo;
import com.system.vo.UserVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;


/**
 * 用户表(Users)表服务实现类
 *
 */
@Service("userService")
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private RedisCache redisCache;
    @Autowired
    private JwtUtil jwtUtil;
    @Override
    @Transactional
    public ResponseResult register(String username, String account, String password){
        //判断是否存在这个用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User u = userMapper.selectOne(queryWrapper);
        //用户存在
        if (!Objects.isNull(u)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.USERNAME_EXIST);
        }
        //用户不存在，进行注册
        User user = new User();
        user.setUsername(username);
        user.setAccount(account);
        user.setRole("user");
        //加密密码
        String md5String = Md5Util.getMD5String(password);
        user.setPasswordHash(md5String);
        userMapper.insert(user);
        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult login(UserLoginDTO request) {
        String account = request.getAccount();
        String password = request.getPassword();

        // 查询用户（不分 admin/student，统一查 user 表）
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getAccount, account);
        User user = userMapper.selectOne(queryWrapper);

        if (user == null || !Md5Util.getMD5String(password).equals(user.getPasswordHash())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.LOGIN_ERROR);
        }

        // 生成 token
        String userId = user.getId().toString();
        String jwt = jwtUtil.createToken(userId);

        // 构造返回的用户信息（包含 role！）
        UserInfoVo userInfoVo = BeanCopyUtils.copyBean(user, UserInfoVo.class);
        // 确保 UserInfoVo 有 role 字段
        userInfoVo.setRole(user.getRole());

        // 缓存到 Redis
        redisCache.setCacheObject("login:" + userId, userInfoVo);

        return ResponseResult.okResult(new UserLoginVo(jwt, userInfoVo));
    }
    @Override
    @Transactional
    public ResponseResult updateInfo(UserUpdateDTO request) {
        //已经通过了controller层的登录验证，所以这里不需要再验证token了
        User user = BeanCopyUtils.copyBean(request, User.class);
        //更新用户信息
        userMapper.updateById(user);
        return ResponseResult.okResult();
    }

    @Override
    @Transactional
    public ResponseResult changePassword(UserChangePwdDTO request) {
        //已经通过了controller层的登录验证，所以这里不需要再验证token了
        //先验证旧密码是否正确,根据id查询用户信息
        Long id = request.getId();
        log.info("id: {}", id);
        User user = userMapper.selectById(id);
        if (Objects.isNull(user) ||!Md5Util.getMD5String(request.getOldPassword()).equals(user.getPasswordHash())) {
            return ResponseResult.errorResult(AppHttpCodeEnum.OLD_PASSWORD_ERROR);
        }
        //加密密码
        String md5String = Md5Util.getMD5String(request.getNewPassword());
        //使用update查找id等于request.getId()的用户，并更新密码
        user.setPasswordHash(md5String);
        userMapper.updateById(user);
        return ResponseResult.okResult();
    }


    @Override
    public ResponseResult getUserList(UserListDTO userListDTO) {
        Integer currentPage = userListDTO.getPageNum() != null ? userListDTO.getPageNum() : 1;
        Integer pageSize = userListDTO.getPageSize() != null ? userListDTO.getPageSize() : 10;


        UserFilterDTO filter = userListDTO.getFilterForm();
        Page<User> page = new Page<>(currentPage, pageSize);

        // 构建查询条件
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();

        if (filter.getUsername() != null && !filter.getUsername().trim().isEmpty()) {
            queryWrapper.like(User::getUsername, filter.getUsername().trim());
        }
        if (filter.getEmail() != null && !filter.getEmail().trim().isEmpty()) {
            queryWrapper.like(User::getEmail, filter.getEmail().trim());
        }
        if (filter.getAddress() != null && !filter.getAddress().trim().isEmpty()) {
            queryWrapper.like(User::getAddress, filter.getAddress().trim());
        }
        if (filter.getRole() != null && !filter.getRole().trim().isEmpty()) {
            queryWrapper.like(User::getRole, filter.getRole().trim());
        }

        queryWrapper.orderByAsc(User::getId);

        // 执行分页查询
        page(page, queryWrapper);

        // 获取数据
        List<User> userList = page.getRecords();

        // 封装VO
        List<UserVo> userVoList = BeanCopyUtils.copyBeanList(userList, UserVo.class);

        // 返回结果
        PageVo pageVo = new PageVo(userVoList, page.getTotal());
        return ResponseResult.okResult(pageVo);
    }

    @Override
    public ResponseResult addUser(AddUserDTO addUserDTO) {
        User newUser = BeanCopyUtils.copyBean(addUserDTO, User.class);
        newUser.setPasswordHash(Md5Util.getMD5String("123456"));
        newUser.setAvatar("https://baitan-bucket.oss-cn-guangzhou.aliyuncs.com/d4e3852a-e825-42d9-abd6-5589601e9fd7.jpg");
        save(newUser);
        return ResponseResult.okResult();
    }


    @Override
    public ResponseResult updateUser(UpdateUserDTO updateUserDTO) {
        User user = BeanCopyUtils.copyBean(updateUserDTO, User.class);
        updateById(user);
        return ResponseResult.okResult();
    }
}
