package com.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("system_message")
public class SystemMessage {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;
    private String content;

    // 1: 店铺公告 (全员), 2: 个人消息
    private Integer type;

    // 目标用户ID (公告则为 null)
    private Long targetUserId;

    // 发送者ID
    private Long senderId;

    // 是否置顶 (0:否, 1:是)
    private Integer isTop;

    // 状态 (0:草稿, 1:已发布)
    private Integer status;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}