package com.system.controller;


import com.system.annotation.RequireAuth;

import com.system.entity.ResponseResult;

import com.system.service.Impl.StatisticsService;
import com.system.vo.DashboardStatsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/stats")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 获取后台管理仪表盘核心数据
     * 包含：订单总量、GMV、完成率、投诉率、好评率、销量排行、趋势图
     * 路径：GET /stats/dashboard
     */
    @GetMapping("/dashboard")
    @RequireAuth // 建议限制为管理员或商家角色
    public ResponseResult getDashboardStats() {
        try {
            DashboardStatsVO stats = statisticsService.getDashboardStats();
            return ResponseResult.okResult(stats);
        } catch (Exception e) {
            log.error("获取统计数据失败", e);
            return ResponseResult.errorResult(com.system.enums.AppHttpCodeEnum.SYSTEM_ERROR, "统计计算失败");
        }
    }
}