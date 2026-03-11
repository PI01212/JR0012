package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("complaint")
public class Complaint {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;
    private Long userId;
    private String reason;           // 投诉原因
    private String evidenceUrls;     // 证据图片URL (JSON字符串)
    private String status;           // 投诉状态
    private String reply;            // 商家回复
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

