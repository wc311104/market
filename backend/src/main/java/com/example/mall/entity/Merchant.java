package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("merchant")
public class Merchant extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String username;

    @JsonIgnore
    private String password;

    private String storeName;

    private String phone;

    private String email;

    private String description;

    private String logo;

    private Integer status;

    private String rejectReason;
}
