package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("cs_message")
public class CsMessage extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Long conversationId;

    private Long senderId;

    private String senderRole;

    private String senderName;

    private String content;

    private String messageType;

    private Integer readStatus;
}
