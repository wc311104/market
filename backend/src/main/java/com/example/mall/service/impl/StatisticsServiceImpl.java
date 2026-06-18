package com.example.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mall.entity.*;
import com.example.mall.mapper.*;
import com.example.mall.service.StatisticsService;
import com.example.mall.vo.StatisticsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Slf4j
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public StatisticsVO.SalesStatistics getSalesStatistics() {
        StatisticsVO.SalesStatistics statistics = new StatisticsVO.SalesStatistics();

        // 总销售额
        BigDecimal totalSales = orderMapper.selectTotalSales();
        statistics.setTotalSales(totalSales != null ? totalSales : BigDecimal.ZERO);

        // 今日销售额
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        BigDecimal todaySales = orderMapper.selectSalesBetween(todayStart, LocalDateTime.now());
        statistics.setTodaySales(todaySales != null ? todaySales : BigDecimal.ZERO);

        // 本周销售额
        LocalDateTime weekStart = LocalDateTime.of(LocalDate.now().with(java.time.DayOfWeek.MONDAY), LocalTime.MIN);
        BigDecimal weekSales = orderMapper.selectSalesBetween(weekStart, LocalDateTime.now());
        statistics.setWeekSales(weekSales != null ? weekSales : BigDecimal.ZERO);

        // 本月销售额
        LocalDateTime monthStart = LocalDateTime.of(LocalDate.now().withDayOfMonth(1), LocalTime.MIN);
        BigDecimal monthSales = orderMapper.selectSalesBetween(monthStart, LocalDateTime.now());
        statistics.setMonthSales(monthSales != null ? monthSales : BigDecimal.ZERO);

        // 订单总数
        Long totalOrders = orderMapper.selectCount(null);
        statistics.setTotalOrders(totalOrders != null ? totalOrders.intValue() : 0);

        // 今日订单数
        Long todayOrders = orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                .ge(Orders::getCreateTime, todayStart));
        statistics.setTodayOrders(todayOrders != null ? todayOrders.intValue() : 0);

        return statistics;
    }

    @Override
    public StatisticsVO.UserStatistics getUserStatistics() {
        StatisticsVO.UserStatistics statistics = new StatisticsVO.UserStatistics();

        Long totalUsers = userMapper.selectCount(null);
        statistics.setTotalUsers(totalUsers != null ? totalUsers.intValue() : 0);

        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime weekStart = LocalDateTime.of(LocalDate.now().with(java.time.DayOfWeek.MONDAY), LocalTime.MIN);
        LocalDateTime monthStart = LocalDateTime.of(LocalDate.now().withDayOfMonth(1), LocalTime.MIN);

        Long todayNew = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .ge(User::getCreateTime, todayStart));
        statistics.setTodayNewUsers(todayNew != null ? todayNew.intValue() : 0);

        Long weekNew = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .ge(User::getCreateTime, weekStart));
        statistics.setWeekNewUsers(weekNew != null ? weekNew.intValue() : 0);

        Long monthNew = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .ge(User::getCreateTime, monthStart));
        statistics.setMonthNewUsers(monthNew != null ? monthNew.intValue() : 0);

        statistics.setActiveUsers(totalUsers != null ? totalUsers.intValue() : 0);

        return statistics;
    }

    @Override
    public StatisticsVO.ProductStatistics getProductStatistics() {
        StatisticsVO.ProductStatistics statistics = new StatisticsVO.ProductStatistics();

        Long totalProducts = productMapper.selectCount(null);
        statistics.setTotalProducts(totalProducts != null ? totalProducts.intValue() : 0);

        Long onSale = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1));
        statistics.setOnSaleProducts(onSale != null ? onSale.intValue() : 0);

        Long offSale = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 0));
        statistics.setOffSaleProducts(offSale != null ? offSale.intValue() : 0);

        Long stockWarning = productMapper.selectCount(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .le(Product::getStock, 10));
        statistics.setStockWarning(stockWarning != null ? stockWarning.intValue() : 0);

        Long totalCategories = categoryMapper.selectCount(null);
        statistics.setTotalCategories(totalCategories != null ? totalCategories.intValue() : 0);

        return statistics;
    }

    @Override
    public StatisticsVO.EChartsData getSalesChartData(String type) {
        StatisticsVO.EChartsData data = new StatisticsVO.EChartsData();
        List<String> xAxis = new ArrayList<>();
        List<Object> salesData = new ArrayList<>();
        List<Object> orderData = new ArrayList<>();
        LocalDate now = LocalDate.now();

        List<Map<String, Object>> series = new ArrayList<>();

        if ("week".equals(type)) {
            for (int i = 6; i >= 0; i--) {
                LocalDate date = now.minusDays(i);
                xAxis.add((date.getMonthValue() < 10 ? "0" : "") + date.getMonthValue() + "/" + (date.getDayOfMonth() < 10 ? "0" : "") + date.getDayOfMonth());
                LocalDateTime dayStart = LocalDateTime.of(date, LocalTime.MIN);
                LocalDateTime dayEnd = LocalDateTime.of(date, LocalTime.MAX);
                BigDecimal daySales = orderMapper.selectSalesBetween(dayStart, dayEnd);
                salesData.add(daySales != null ? daySales : BigDecimal.ZERO);
                Long dayOrders = orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                        .ge(Orders::getCreateTime, dayStart)
                        .le(Orders::getCreateTime, dayEnd));
                orderData.add(dayOrders != null ? dayOrders : 0);
            }
        } else if ("month".equals(type)) {
            for (int i = 29; i >= 0; i--) {
                LocalDate date = now.minusDays(i);
                xAxis.add((date.getMonthValue() < 10 ? "0" : "") + date.getMonthValue() + "/" + (date.getDayOfMonth() < 10 ? "0" : "") + date.getDayOfMonth());
                LocalDateTime dayStart = LocalDateTime.of(date, LocalTime.MIN);
                LocalDateTime dayEnd = LocalDateTime.of(date, LocalTime.MAX);
                BigDecimal daySales = orderMapper.selectSalesBetween(dayStart, dayEnd);
                salesData.add(daySales != null ? daySales : BigDecimal.ZERO);
                Long dayOrders = orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                        .ge(Orders::getCreateTime, dayStart)
                        .le(Orders::getCreateTime, dayEnd));
                orderData.add(dayOrders != null ? dayOrders : 0);
            }
        } else {
            for (int i = 11; i >= 0; i--) {
                LocalDate date = now.minusMonths(i);
                xAxis.add(date.getYear() + "/" + (date.getMonthValue() < 10 ? "0" : "") + date.getMonthValue());
                LocalDateTime monthStart = LocalDateTime.of(date.withDayOfMonth(1), LocalTime.MIN);
                LocalDateTime monthEnd = LocalDateTime.of(date.withDayOfMonth(date.lengthOfMonth()), LocalTime.MAX);
                BigDecimal monthSales = orderMapper.selectSalesBetween(monthStart, monthEnd);
                salesData.add(monthSales != null ? monthSales : BigDecimal.ZERO);
                Long monthOrders = orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                        .ge(Orders::getCreateTime, monthStart)
                        .le(Orders::getCreateTime, monthEnd));
                orderData.add(monthOrders != null ? monthOrders : 0);
            }
        }

        data.setXAxis(xAxis);
        data.setLegend(Arrays.asList("销售额", "订单数"));

        Map<String, Object> salesSeries = new HashMap<>();
        salesSeries.put("name", "销售额");
        salesSeries.put("type", "line");
        salesSeries.put("data", salesData);
        salesSeries.put("smooth", true);
        series.add(salesSeries);

        Map<String, Object> orderSeries = new HashMap<>();
        orderSeries.put("name", "订单数");
        orderSeries.put("type", "bar");
        orderSeries.put("data", orderData);
        series.add(orderSeries);

        data.setSeries(series);
        return data;
    }

    @Override
    public StatisticsVO.EChartsData getUserChartData(String type) {
        StatisticsVO.EChartsData data = new StatisticsVO.EChartsData();
        List<String> xAxis = new ArrayList<>();
        List<Object> newUserData = new ArrayList<>();
        List<Object> activeUserData = new ArrayList<>();
        LocalDate now = LocalDate.now();

        List<Map<String, Object>> series = new ArrayList<>();

        if ("week".equals(type)) {
            for (int i = 6; i >= 0; i--) {
                LocalDate date = now.minusDays(i);
                xAxis.add((date.getMonthValue() < 10 ? "0" : "") + date.getMonthValue() + "/" + (date.getDayOfMonth() < 10 ? "0" : "") + date.getDayOfMonth());
                LocalDateTime dayStart = LocalDateTime.of(date, LocalTime.MIN);
                LocalDateTime dayEnd = LocalDateTime.of(date, LocalTime.MAX);
                Long newUsers = userMapper.selectCount(new LambdaQueryWrapper<User>()
                        .ge(User::getCreateTime, dayStart)
                        .le(User::getCreateTime, dayEnd));
                newUserData.add(newUsers != null ? newUsers : 0);
                activeUserData.add(newUsers != null ? newUsers : 0);
            }
        } else if ("month".equals(type)) {
            for (int i = 29; i >= 0; i--) {
                LocalDate date = now.minusDays(i);
                xAxis.add((date.getMonthValue() < 10 ? "0" : "") + date.getMonthValue() + "/" + (date.getDayOfMonth() < 10 ? "0" : "") + date.getDayOfMonth());
                LocalDateTime dayStart = LocalDateTime.of(date, LocalTime.MIN);
                LocalDateTime dayEnd = LocalDateTime.of(date, LocalTime.MAX);
                Long newUsers = userMapper.selectCount(new LambdaQueryWrapper<User>()
                        .ge(User::getCreateTime, dayStart)
                        .le(User::getCreateTime, dayEnd));
                newUserData.add(newUsers != null ? newUsers : 0);
                activeUserData.add(newUsers != null ? newUsers : 0);
            }
        } else {
            for (int i = 11; i >= 0; i--) {
                LocalDate date = now.minusMonths(i);
                xAxis.add(date.getYear() + "/" + (date.getMonthValue() < 10 ? "0" : "") + date.getMonthValue());
                LocalDateTime monthStart = LocalDateTime.of(date.withDayOfMonth(1), LocalTime.MIN);
                LocalDateTime monthEnd = LocalDateTime.of(date.withDayOfMonth(date.lengthOfMonth()), LocalTime.MAX);
                Long newUsers = userMapper.selectCount(new LambdaQueryWrapper<User>()
                        .ge(User::getCreateTime, monthStart)
                        .le(User::getCreateTime, monthEnd));
                newUserData.add(newUsers != null ? newUsers : 0);
                activeUserData.add(newUsers != null ? newUsers : 0);
            }
        }

        data.setXAxis(xAxis);
        data.setLegend(Arrays.asList("新增用户", "活跃用户"));

        Map<String, Object> newUserSeries = new HashMap<>();
        newUserSeries.put("name", "新增用户");
        newUserSeries.put("type", "line");
        newUserSeries.put("data", newUserData);
        newUserSeries.put("smooth", true);
        series.add(newUserSeries);

        Map<String, Object> activeUserSeries = new HashMap<>();
        activeUserSeries.put("name", "活跃用户");
        activeUserSeries.put("type", "line");
        activeUserSeries.put("data", activeUserData);
        activeUserSeries.put("smooth", true);
        series.add(activeUserSeries);

        data.setSeries(series);
        return data;
    }

    @Override
    public StatisticsVO.EChartsData getCategorySalesChart() {
        StatisticsVO.EChartsData data = new StatisticsVO.EChartsData();
        List<Map<String, Object>> series = new ArrayList<>();

        List<Category> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getLevel, 1)
                .orderByAsc(Category::getSort));

        List<String> legend = new ArrayList<>();
        for (Category cat : categories) {
            legend.add(cat.getName());
            Map<String, Object> pieData = new HashMap<>();
            pieData.put("value", productMapper.selectCount(new LambdaQueryWrapper<Product>()
                    .eq(Product::getCategoryId, cat.getId())
                    .eq(Product::getStatus, 1)));
            pieData.put("name", cat.getName());
            series.add(pieData);
        }

        if (legend.isEmpty()) {
            legend.add("未分类");
            Map<String, Object> pieData = new HashMap<>();
            pieData.put("value", 1);
            pieData.put("name", "未分类");
            series.add(pieData);
        }

        data.setLegend(legend);

        List<Map<String, Object>> seriesList = new ArrayList<>();
        Map<String, Object> pieSeries = new HashMap<>();
        pieSeries.put("name", "分类销售");
        pieSeries.put("type", "pie");
        pieSeries.put("radius", "50%");
        pieSeries.put("data", series);
        seriesList.add(pieSeries);

        data.setSeries(seriesList);
        return data;
    }

    @Override
    public StatisticsVO.EChartsData getOrderStatusChart() {
        StatisticsVO.EChartsData data = new StatisticsVO.EChartsData();
        List<Map<String, Object>> series = new ArrayList<>();
        String[] statusNames = {"待付款", "待发货", "已发货", "已完成", "已取消", "售后中"};
        int[] statusValues = {0, 1, 2, 3, 4, 5};

        for (int i = 0; i < statusNames.length; i++) {
            Long count = orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                    .eq(Orders::getOrderStatus, statusValues[i]));
            Map<String, Object> pieData = new HashMap<>();
            pieData.put("value", count != null ? count : 0);
            pieData.put("name", statusNames[i]);
            series.add(pieData);
        }

        data.setLegend(Arrays.asList(statusNames));

        List<Map<String, Object>> seriesList = new ArrayList<>();
        Map<String, Object> pieSeries = new HashMap<>();
        pieSeries.put("name", "订单状态");
        pieSeries.put("type", "pie");
        pieSeries.put("radius", Arrays.asList("40%", "70%"));
        pieSeries.put("data", series);
        seriesList.add(pieSeries);

        data.setSeries(seriesList);
        return data;
    }
}
