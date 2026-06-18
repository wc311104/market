package com.example.mall.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "使用优惠券参数")
public class CouponUseDTO {

    @NotNull(message = "用户优惠券ID不能为空")
    @ApiModelProperty(value = "用户优惠券ID", required = true)
    private Long userCouponId;

    @NotNull(message = "订单金额不能为空")
    @ApiModelProperty(value = "订单金额", required = true)
    private BigDecimal orderAmount;

    @ApiModelProperty(value = "商品ID列表，用于验证使用范围")
    private List<Long> goodsIds;

    @ApiModelProperty(value = "分类ID列表，用于验证使用范围")
    private List<Long> categoryIds;
}
