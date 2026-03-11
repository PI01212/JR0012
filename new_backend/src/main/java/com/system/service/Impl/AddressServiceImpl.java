package com.system.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.system.entity.Address;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.mapper.AddressMapper;
import com.system.service.AddressService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Slf4j
@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements AddressService {

    /**
     * 获取当前用户的所有地址列表
     */
    @Override
    public ResponseResult getUserAddresses(Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault) // 默认地址排前面
                .orderByDesc(Address::getId);       // 新创建的排前面

        List<Address> addresses = this.list(wrapper);
        return ResponseResult.okResult(addresses);
    }

    /**
     * 获取单个地址详情 (并校验归属权)
     */
    @Override
    public ResponseResult getAddressDetail(Long addressId, Long userId) {
        Address address = this.getById(addressId);
        if (address == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "地址不存在");
        }
        if (!address.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.FORBIDDEN, "无权查看该地址");
        }
        return ResponseResult.okResult(address);
    }

    /**
     * 新增地址
     * 逻辑：如果设为默认，需先将该用户其他默认地址取消默认
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult addAddress(Address address, Long userId) {
        // 1. 基础校验
        if (address.getReceiverName() == null || address.getPhone() == null || address.getDetailAddress() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "收件人、电话和详细地址不能为空");
        }

        // 2. 填充用户ID (防止前端篡改)
        address.setUserId(userId);

        // 3. 处理默认地址逻辑
        if (Boolean.TRUE.equals(address.getIsDefault())) {
            // 将该用户其他所有地址的 isDefault 设为 false
            cancelAllDefaults(userId);
        } else {
            // 如果没设默认，且该用户还没有任何地址，则强制设为默认
            Long count = this.count(new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId));
            if (count == 0) {
                address.setIsDefault(true);
            }
        }

        // 4. 插入数据库
        boolean save = this.save(address);
        if (save) {
            return ResponseResult.okResult(address);
        } else {
            return ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "添加地址失败");
        }
    }

    /**
     * 修改地址
     * 逻辑：同新增，需处理默认地址互斥
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult updateAddress(Address address, Long userId) {
        if (address.getId() == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.PARAM_INVALID, "地址ID不能为空");
        }

        // 1. 查询原地址，校验归属权
        Address oldAddress = this.getById(address.getId());
        if (oldAddress == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "地址不存在");
        }
        if (!oldAddress.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.FORBIDDEN, "无权修改该地址");
        }

        // 2. 处理默认地址逻辑
        if (Boolean.TRUE.equals(address.getIsDefault())) {
            // 如果要设为默认，先取消该用户所有地址的默认状态
            // 注意：这里不需要排除自己，因为更新后自己会变成 true，SQL 更新时覆盖即可，或者为了严谨可以排除 ID
            cancelAllDefaults(userId);
        }

        // 如果不传 isDefault，保持原值；如果传了 false，则直接更新
        // 拷贝非空属性到旧对象，或者直接构建更新条件
        // 这里使用 MyBatis-Plus 的 updateById，需要确保对象完整或只更新特定字段
        // 为安全起见，我们手动构建更新对象
        Address updateObj = new Address();
        updateObj.setId(address.getId());
        updateObj.setReceiverName(address.getReceiverName());
        updateObj.setPhone(address.getPhone());
        updateObj.setProvince(address.getProvince());
        updateObj.setCity(address.getCity());
        updateObj.setDistrict(address.getDistrict());
        updateObj.setDetailAddress(address.getDetailAddress());
        updateObj.setIsDefault(address.getIsDefault() != null ? address.getIsDefault() : oldAddress.getIsDefault());

        boolean update = this.updateById(updateObj);

        return update ? ResponseResult.okResult() : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "修改地址失败");
    }

    /**
     * 删除地址
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult deleteAddress(Long addressId, Long userId) {
        Address address = this.getById(addressId);
        if (address == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "地址不存在");
        }
        if (!address.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.FORBIDDEN, "无权删除该地址");
        }

        // 可选策略：如果删除的是默认地址，且还有其他地址，是否自动将第一个设为默认？
        // 这里简单处理：直接删除。前端可在删除后重新选择默认。

        boolean remove = this.removeById(addressId);
        return remove ? ResponseResult.okResult() : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "删除失败");
    }

    /**
     * 单独设置默认地址
     * 场景：用户点击“设为默认”按钮
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResponseResult setDefaultAddress(Long addressId, Long userId) {
        Address address = this.getById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            return ResponseResult.errorResult(AppHttpCodeEnum.DATA_NOT_EXIST, "地址不存在或无权限");
        }

        // 1. 取消所有默认
        cancelAllDefaults(userId);

        // 2. 设置当前为默认
        Address updateObj = new Address();
        updateObj.setId(addressId);
        updateObj.setIsDefault(true);

        boolean update = this.updateById(updateObj);
        return update ? ResponseResult.okResult() : ResponseResult.errorResult(AppHttpCodeEnum.SYSTEM_ERROR, "设置默认失败");
    }

    /**
     * 辅助方法：取消某用户所有地址的默认状态
     */
    private void cancelAllDefaults(Long userId) {
        Address updateObj = new Address();
        updateObj.setIsDefault(false);

        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId)
                .eq(Address::getIsDefault, true); // 只更新原本是默认的，提高效率

        this.update(updateObj, wrapper);
    }
}