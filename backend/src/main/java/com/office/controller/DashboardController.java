package com.office.controller;

import com.office.service.DashboardService;
import com.office.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 首页仪表盘控制器
 * 提供系统统计数据接口
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /** 获取仪表盘统计数据 */
    @GetMapping("/statistics")
    public Result statistics() {
        return Result.success(dashboardService.getStatistics());
    }
}
