package com.seckill.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 响应状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResponseCodeEnum {

    SUCCESS(200, "操作成功"),
    ERROR(500, "操作失败"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),

    // 业务异常
    PARAM_ERROR(1001, "参数错误"),
    USER_NOT_EXIST(1002, "用户不存在"),
    USER_ALREADY_EXIST(1003, "用户已存在"),
    PASSWORD_ERROR(1004, "密码错误"),
    CAPTCHA_ERROR(1005, "验证码错误"),
    CAPTCHA_EXPIRED(1006, "验证码已过期"),

    // 商品相关
    PRODUCT_NOT_EXIST(2001, "商品不存在"),
    PRODUCT_STOCK_NOT_ENOUGH(2002, "库存不足"),
    PRODUCT_STATUS_ERROR(2003, "商品状态异常"),

    // 秒杀相关
    SECKILL_NOT_EXIST(3001, "秒杀活动不存在"),
    SECKILL_NOT_STARTED(3002, "秒杀尚未开始"),
    SECKILL_ALREADY_ENDED(3003, "秒杀已结束"),
    SECKILL_STOCK_EMPTY(3004, "秒杀库存已抢光"),
    SECKILL_LIMIT_EXCEEDED(3005, "超出限购数量"),
    SECKILL_ALREADY_PURCHASED(3006, "您已经购买过该商品"),

    // 订单相关
    ORDER_NOT_EXIST(4001, "订单不存在"),
    ORDER_CREATE_FAILED(4002, "订单创建失败"),
    ORDER_PAY_FAILED(4003, "支付失败"),
    ORDER_STATUS_ERROR(4004, "订单状态异常"),

    // 系统相关
    SYSTEM_BUSY(9001, "系统繁忙，请稍后重试"),
    SYSTEM_ERROR(9999, "系统异常");

    private final Integer code;
    private final String message;

    public static ResponseCodeEnum fromCode(Integer code) {
        for (ResponseCodeEnum item : values()) {
            if (item.getCode().equals(code)) {
                return item;
            }
        }
        return ERROR;
    }
}
