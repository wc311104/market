package com.example.mall.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "创建订单参数")
public class OrderCreateDTO {

    @NotNull(message = "收货地址ID不能为空")
    @ApiModelProperty(value = "收货地址ID", required = true)
    private Long addressId;

    @ApiModelProperty(value = "优惠券ID")
    private Long couponId;

    @ApiModelProperty(value = "支付方式: 1-支付宝, 2-微信, 3-余额", example = "1")
    private Integer payType = 1;

    @ApiModelProperty(value = "订单备注")
    private String remark;

    @ApiModelProperty(value = "运费金额")
    private BigDecimal freightAmount;

    @NotEmpty(message = "商品列表不能为空")
    @ApiModelProperty(value = "商品列表", required = true)
    @Valid
    private List<OrderItemDTO> goodsList;

    @Data
    @ApiModel(value = "订单项参数")
    public static class OrderItemDTO {

        @NotNull(message = "商品ID不能为空")
        @ApiModelProperty(value = "商品ID", required = true)
        private Long goodsId;

        @NotNull(message = "商品数量不能为空")
        @ApiModelProperty(value = "商品数量", required = true, example = "1")
        private Integer quantity;

        @ApiModelProperty(value = "规格ID")
        private Long skuId;
    }
}
