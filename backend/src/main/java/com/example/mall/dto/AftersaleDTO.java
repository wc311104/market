package com.example.mall.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "售后申请参数")
public class AftersaleDTO {

    @NotNull(message = "订单ID不能为空")
    @ApiModelProperty(value = "订单ID", required = true)
    private Long orderId;

    @NotNull(message = "订单项ID不能为空")
    @ApiModelProperty(value = "订单项ID", required = true)
    private Long orderItemId;

    @NotNull(message = "售后类型不能为空")
    @ApiModelProperty(value = "售后类型: 1-退款, 2-退货退款, 3-换货", required = true)
    private Integer aftersaleType;

    @NotBlank(message = "售后原因不能为空")
    @ApiModelProperty(value = "售后原因", required = true)
    private String aftersaleReason;

    @ApiModelProperty(value = "售后描述")
    private String aftersaleDescription;

    @ApiModelProperty(value = "凭证图片列表")
    private List<String> aftersaleImages;

    @NotNull(message = "申请退款金额不能为空")
    @ApiModelProperty(value = "申请退款金额", required = true)
    private BigDecimal refundAmount;
}
