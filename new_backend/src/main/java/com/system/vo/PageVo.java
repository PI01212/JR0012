package com.system.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageVo<T> {
    // 当前页数据列表
    private List<T> rows;

    // 总记录数
    private Long total;

    // 当前页码
    private Integer pageNum;

    // 每页显示条数
    private Integer pageSize;

    // 总页数
    private Integer pages;

    // 构造函数（兼容旧代码）
    public PageVo(List<T> rows, Long total) {
        this.rows = rows;
        this.total = total;
    }

    public PageVo(List<T> rows, Integer total) {
        this.rows = rows;
        this.total = total != null ? total.longValue() : 0L;
    }

    // 新增构造函数，接受 Long 类型的 total
    public PageVo(List<T> rows, Long total, Integer pageNum, Integer pageSize) {
        this.rows = rows;
        this.total = total != null ? total : 0L;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        if (pageSize != null && pageSize > 0) {
            this.pages = (int) Math.ceil(this.total.doubleValue() / pageSize);
        }
    }

    // 保留原有的构造函数
    public PageVo(List<T> rows, Integer total, Integer pageNum, Integer pageSize) {
        this.rows = rows;
        this.total = total != null ? total.longValue() : 0L;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
        if (pageSize != null && pageSize > 0) {
            this.pages = (int) Math.ceil(this.total.doubleValue() / pageSize);
        }
    }
}