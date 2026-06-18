package com.example.mall.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@ApiModel(value = "统计数据VO", description = "统计数据响应对象")
public class StatisticsVO {

    @Data
    @ApiModel(value = "销售统计", description = "销售统计数据")
    public static class SalesStatistics {
        @ApiModelProperty(value = "总销售额")
        private BigDecimal totalSales;

        @ApiModelProperty(value = "今日销售额")
        private BigDecimal todaySales;

        @ApiModelProperty(value = "本周销售额")
        private BigDecimal weekSales;

        @ApiModelProperty(value = "本月销售额")
        private BigDecimal monthSales;

        @ApiModelProperty(value = "订单总数")
        private Integer totalOrders;

        @ApiModelProperty(value = "今日订单数")
        private Integer todayOrders;
    }

    @Data
    @ApiModel(value = "用户统计", description = "用户统计数据")
    public static class UserStatistics {
        @ApiModelProperty(value = "用户总数")
        private Integer totalUsers;

        @ApiModelProperty(value = "今日新增用户")
        private Integer todayNewUsers;

        @ApiModelProperty(value = "本周新增用户")
        private Integer weekNewUsers;

        @ApiModelProperty(value = "本月新增用户")
        private Integer monthNewUsers;

        @ApiModelProperty(value = "活跃用户数")
        private Integer activeUsers;
    }

    @Data
    @ApiModel(value = "商品统计", description = "商品统计数据")
    public static class ProductStatistics {
        @ApiModelProperty(value = "商品总数")
        private Integer totalProducts;

        @ApiModelProperty(value = "上架商品数")
        private Integer onSaleProducts;

        @ApiModelProperty(value = "下架商品数")
        private Integer offSaleProducts;

        @ApiModelProperty(value = "库存预警数")
        private Integer stockWarning;

        @ApiModelProperty(value = "分类总数")
        private Integer totalCategories;
    }

    @Data
    @ApiModel(value = "ECharts数据", description = "ECharts图表数据")
    public static class EChartsData {
        @ApiModelProperty(value = "X轴数据")
        private List<String> xAxis;

        @ApiModelProperty(value = "Y轴数据")
        private List<Object> yAxis;

        @ApiModelProperty(value = "系列数据")
        private List<Map<String, Object>> series;

        @ApiModelProperty(value = "图例数据")
        private List<String> legend;
    }
}
