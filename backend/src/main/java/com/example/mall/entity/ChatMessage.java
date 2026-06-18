package com.example.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("chat_message")
@ApiModel(value = "WebSocket聊天记录", description = "WebSocket聊天记录实体")
public class ChatMessage extends BaseEntity {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "发送者ID")
    private Long senderId;

    @ApiModelProperty(value = "接收者ID")
    private Long receiverId;

    @ApiModelProperty(value = "发送者类型：user-用户，admin-管理员")
    private String senderType;

    @ApiModelProperty(value = "消息类型：text-文本，image-图片，file-文件")
    private String messageType;

    @ApiModelProperty(value = "消息内容")
    private String content;

    @ApiModelProperty(value = "是否已读：0-未读，1-已读")
    private Integer isRead;

    @ApiModelProperty(value = "会话ID")
    private String sessionId;
}
