package com.system.dto.User;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserListDTO {
    private Integer pageNum;  // 当前页码
    private Integer pageSize;     // 每页数量
    private UserFilterDTO filterForm; // 查询条件
}