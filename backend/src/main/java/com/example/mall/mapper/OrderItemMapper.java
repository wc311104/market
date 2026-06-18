package com.example.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.mall.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {

    @Select("SELECT COALESCE(SUM(oi.goods_amount), 0) FROM order_item oi " +
            "JOIN orders o ON oi.order_id = o.id " +
            "WHERE o.pay_time IS NOT NULL AND o.create_time >= #{start} AND o.create_time <= #{end}")
    BigDecimal selectItemSalesBetween(LocalDateTime start, LocalDateTime end);

    @Select("SELECT COALESCE(SUM(oi.goods_amount), 0) FROM order_item oi " +
            "JOIN orders o ON oi.order_id = o.id " +
            "WHERE o.pay_time IS NOT NULL")
    BigDecimal selectTotalItemSales();
}
