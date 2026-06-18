package com.example.mall.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.mall.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Mapper
public interface OrderMapper extends BaseMapper<Orders> {

    @Select("SELECT COALESCE(SUM(pay_amount), 0) FROM orders WHERE pay_time IS NOT NULL")
    BigDecimal selectTotalSales();

    @Select("SELECT COALESCE(SUM(pay_amount), 0) FROM orders WHERE pay_time IS NOT NULL AND create_time >= #{start} AND create_time <= #{end}")
    BigDecimal selectSalesBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
