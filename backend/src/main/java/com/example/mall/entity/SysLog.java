package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_log")
@ApiModel(value = "操作日志", description = "操作日志实体")
public class SysLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "操作人ID")
    private Long userId;

    @ApiModelProperty(value = "操作人用户名")
    private String username;

    @ApiModelProperty(value = "操作模块")
    private String module;

    @ApiModelProperty(value = "操作描述")
    private String operation;

    @ApiModelProperty(value = "请求方法")
    private String method;

    @ApiModelProperty(value = "请求参数")
    private String params;

    @ApiModelProperty(value = "执行时长（毫秒）")
    private Long executionTime;

    @ApiModelProperty(value = "IP地址")
    private String ip;

    @ApiModelProperty(value = "操作状态：0-成功，1-失败")
    private Integer status;

    @ApiModelProperty(value = "错误信息")
    private String errorMsg;
}
