package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cs_conversation")
public class CsConversation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long userId;

    private String userName;

    private Long merchantId;

    private String merchantName;

    private Long adminId;

    private Integer status;

    private String lastMessage;

    private LocalDateTime lastMessageTime;
}
