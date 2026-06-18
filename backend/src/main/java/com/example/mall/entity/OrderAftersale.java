package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_aftersale")
@ApiModel(value = "售后申请")
public class OrderAftersale extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "售后单号")
    private String aftersaleNo;

    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    @ApiModelProperty(value = "订单号")
    private String orderNo;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "订单项ID")
    private Long orderItemId;

    @ApiModelProperty(value = "商品ID")
    private Long goodsId;

    @ApiModelProperty(value = "商品名称")
    private String goodsName;

    @ApiModelProperty(value = "商品图片")
    private String goodsImage;

    @ApiModelProperty(value = "售后类型: 1-退款, 2-退货退款, 3-换货")
    private Integer aftersaleType;

    @ApiModelProperty(value = "售后原因")
    private String aftersaleReason;

    @ApiModelProperty(value = "售后描述")
    private String aftersaleDescription;

    @ApiModelProperty(value = "凭证图片，多个逗号分隔")
    private String aftersaleImages;

    @ApiModelProperty(value = "申请退款金额")
    private BigDecimal refundAmount;

    @ApiModelProperty(value = "售后状态: 0-待处理, 1-已同意, 2-已拒绝, 3-已完成, 4-已取消")
    private Integer aftersaleStatus;

    @ApiModelProperty(value = "处理备注")
    private String handleRemark;

    @ApiModelProperty(value = "处理时间")
    private LocalDateTime handleTime;

    @ApiModelProperty(value = "退款时间")
    private LocalDateTime refundTime;
}
