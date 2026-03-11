package com.system.controller;

import com.system.annotation.RequireAuth;
import com.system.entity.Address;
import com.system.entity.ResponseResult;
import com.system.enums.AppHttpCodeEnum;
import com.system.service.AddressService;
import com.system.utils.AuthUtils;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    /**
     * 获取当前用户地址列表
     * GET /address/list
     */
    @GetMapping("/list")
    @RequireAuth
    public ResponseResult list() {
        Long userId = AuthUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(AppHttpCodeEnum.NEED_LOGIN);
        }
        return addressService.getUserAddresses(userId);
    }

    /**
     * 获取地址详情
     * GET /address/{id}
     */
    @GetMapping("/{id}")
    @RequireAuth
    public ResponseResult detail(@PathVariable Long id) {
        Long userId = AuthUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.NEED_LOGIN);
        }
        return addressService.getAddressDetail(id, userId);
    }

    /**
     * 新增地址
     * POST /address
     */
    @PostMapping
    @RequireAuth
    public ResponseResult add(@RequestBody Address address) {
        Long userId = AuthUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.NEED_LOGIN);
        }
        // 前端传来的 address 不应包含 userId，由后端注入，确保安全
        return addressService.addAddress(address, userId);
    }

    /**
     * 修改地址
     * PUT /address
     */
    @PutMapping
    @RequireAuth
    public ResponseResult update(@RequestBody Address address) {
        Long userId = AuthUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.NEED_LOGIN);
        }
        return addressService.updateAddress(address, userId);
    }

    /**
     * 删除地址
     * DELETE /address/{id}
     */
    @DeleteMapping("/{id}")
    @RequireAuth
    public ResponseResult delete(@PathVariable Long id) {
        Long userId = AuthUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.NEED_LOGIN);
        }
        return addressService.deleteAddress(id, userId);
    }

    /**
     * 设为默认地址
     * PUT /address/default/{id}
     */
    @PutMapping("/default/{id}")
    @RequireAuth
    public ResponseResult setDefault(@PathVariable Long id) {
        Long userId = AuthUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.NEED_LOGIN);
        }
        return addressService.setDefaultAddress(id, userId);
    }
}