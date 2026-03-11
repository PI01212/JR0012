package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("`order`")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNumber;      // 订单号
    private Long userId;             // 用户ID
    private String status;           // 订单状态
    private BigDecimal totalAmount;  // 总金额

    // --- 新增字段开始 ---
    private String receiverName;         // 收件人姓名
    private String receiverPhone;        // 收件人电话
    private String receiverProvince;     // 省份
    private String receiverCity;         // 城市
    private String receiverDistrict;     // 区/县
    private String receiverDetailAddress;// 详细地址
    // --- 新增字段结束 ---
    private String note;             // 订单备注
    private String paymentMethod;    // 支付方式

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime payTime;       // 支付时间
    private LocalDateTime deliveryTime;  // 配送时间
    private LocalDateTime receiveTime;   // 收货时间

    // 关联属性，不在数据库中存储
    @TableField(exist = false)
    private List<OrderItem> orderItems;  // 订单项列表
}