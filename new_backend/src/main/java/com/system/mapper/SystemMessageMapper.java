package com.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.system.entity.SystemMessage;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.repository.query.Param;

@Mapper
public interface SystemMessageMapper extends BaseMapper<SystemMessage> {
    // 自定义 SQL 批量标记已读
    int batchMarkAsRead(@Param("userId") Long userId);
}