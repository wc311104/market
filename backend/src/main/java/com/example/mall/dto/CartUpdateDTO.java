package com.example.mall.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "更新购物车DTO")
public class CartUpdateDTO {

    @ApiModelProperty(value = "购物车ID", required = true)
    @NotNull(message = "购物车ID不能为空")
    private Long id;

    @ApiModelProperty(value = "数量", required = true, example = "1")
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量最小为1")
    private Integer quantity;

    @ApiModelProperty(value = "是否选中：0-未选中，1-已选中", example = "1")
    private Integer selected;
}
