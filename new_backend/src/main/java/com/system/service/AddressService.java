package com.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.system.entity.Address;
import com.system.entity.ResponseResult;

import java.util.List;

public interface AddressService extends IService<Address> {

    // 获取当前用户的地址列表
    ResponseResult getUserAddresses(Long userId);

    // 获取单个地址详情
    ResponseResult getAddressDetail(Long addressId, Long userId);

    // 新增地址 (自动处理默认地址逻辑)
    ResponseResult addAddress(Address address, Long userId);

    // 修改地址 (自动处理默认地址逻辑)
    ResponseResult updateAddress(Address address, Long userId);

    // 删除地址
    ResponseResult deleteAddress(Long addressId, Long userId);

    // 设置默认地址
    ResponseResult setDefaultAddress(Long addressId, Long userId);
}