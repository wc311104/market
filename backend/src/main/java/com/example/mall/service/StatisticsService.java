package com.example.mall.service;

import com.example.mall.vo.StatisticsVO;

public interface StatisticsService {

    StatisticsVO.SalesStatistics getSalesStatistics();

    StatisticsVO.UserStatistics getUserStatistics();

    StatisticsVO.ProductStatistics getProductStatistics();

    StatisticsVO.EChartsData getSalesChartData(String type);

    StatisticsVO.EChartsData getUserChartData(String type);

    StatisticsVO.EChartsData getCategorySalesChart();

    StatisticsVO.EChartsData getOrderStatusChart();
}
