package com.example.mall.common;

import lombok.Getter;

@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAILED(500, "操作失败"),
    VALIDATE_FAILED(400, "参数检验失败"),
    UNAUTHORIZED(401, "暂未登录或token已经过期"),
    FORBIDDEN(403, "没有相关权限"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    SERVER_ERROR(500, "服务器内部错误"),

    USER_NOT_EXIST(1001, "用户不存在"),
    USER_PASSWORD_ERROR(1002, "用户名或密码错误"),
    USER_DISABLED(1003, "用户已被禁用"),
    USER_ALREADY_EXIST(1004, "用户名已存在"),
    TOKEN_INVALID(1005, "Token无效或已过期"),
    TOKEN_EMPTY(1006, "Token不能为空"),

    GOODS_NOT_EXIST(2001, "商品不存在"),
    GOODS_STOCK_NOT_ENOUGH(2002, "商品库存不足"),
    GOODS_ALREADY_EXIST(2003, "商品已存在"),

    ORDER_NOT_EXIST(3001, "订单不存在"),
    ORDER_STATUS_ERROR(3002, "订单状态错误"),
    ORDER_CANNOT_CANCEL(3003, "订单无法取消"),

    CART_EMPTY(4001, "购物车为空"),

    UPLOAD_FAILED(5001, "文件上传失败"),
    FILE_TYPE_ERROR(5002, "文件类型错误"),
    FILE_SIZE_ERROR(5003, "文件大小超出限制");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
