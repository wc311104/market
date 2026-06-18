package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payment_record")
public class PaymentRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long orderId;

    private String orderNo;

    private String payMethod;

    private String tradeNo;

    private BigDecimal amount;

    private Integer status;

    private String callbackPayload;
}
