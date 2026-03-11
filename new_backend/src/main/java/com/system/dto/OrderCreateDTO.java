package com.system.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderCreateDTO {
    private List<Long> cartItemIds;  // 购物车项ID列表
    private String note;             // 订单备注
    private String paymentMethod;    // 支付方式
    private String receiverName;         // 收件人姓名
    private String receiverPhone;        // 收件人电话
    private String receiverProvince;     // 省份
    private String receiverCity;         // 城市
    private String receiverDistrict;     // 区/县
    private String receiverDetailAddress;// 详细地址
}