package com.example.mall.controller.admin;

import com.example.mall.common.Result;
import com.example.mall.service.StatisticsService;
import com.example.mall.vo.StatisticsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "后台-数据统计")
@RestController
@RequestMapping("/admin/statistics")
public class AdminStatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @ApiOperation("销售统计概览")
    @GetMapping("/sales")
    public Result<StatisticsVO.SalesStatistics> getSalesStatistics() {
        StatisticsVO.SalesStatistics statistics = statisticsService.getSalesStatistics();
        return Result.success(statistics);
    }

    @ApiOperation("用户统计概览")
    @GetMapping("/user")
    public Result<StatisticsVO.UserStatistics> getUserStatistics() {
        StatisticsVO.UserStatistics statistics = statisticsService.getUserStatistics();
        return Result.success(statistics);
    }

    @ApiOperation("商品统计概览")
    @GetMapping("/product")
    public Result<StatisticsVO.ProductStatistics> getProductStatistics() {
        StatisticsVO.ProductStatistics statistics = statisticsService.getProductStatistics();
        return Result.success(statistics);
    }

    @ApiOperation("销售趋势图表数据")
    @GetMapping("/chart/sales")
    public Result<StatisticsVO.EChartsData> getSalesChart(
            @ApiParam("类型：week-周，month-月，year-年") @RequestParam(defaultValue = "week") String type) {
        StatisticsVO.EChartsData data = statisticsService.getSalesChartData(type);
        return Result.success(data);
    }

    @ApiOperation("用户增长图表数据")
    @GetMapping("/chart/user")
    public Result<StatisticsVO.EChartsData> getUserChart(
            @ApiParam("类型：week-周，month-月，year-年") @RequestParam(defaultValue = "week") String type) {
        StatisticsVO.EChartsData data = statisticsService.getUserChartData(type);
        return Result.success(data);
    }

    @ApiOperation("分类销售图表数据")
    @GetMapping("/chart/category")
    public Result<StatisticsVO.EChartsData> getCategoryChart() {
        StatisticsVO.EChartsData data = statisticsService.getCategorySalesChart();
        return Result.success(data);
    }

    @ApiOperation("订单状态图表数据")
    @GetMapping("/chart/order")
    public Result<StatisticsVO.EChartsData> getOrderChart() {
        StatisticsVO.EChartsData data = statisticsService.getOrderStatusChart();
        return Result.success(data);
    }
}
