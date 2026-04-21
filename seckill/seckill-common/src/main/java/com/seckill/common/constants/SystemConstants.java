package com.seckill.common.constants;

/**
 * 系统常量类
 */
public class SystemConstants {

    /**
     * Redis Key 前缀
     */
    public static final String REDIS_KEY_PREFIX = "seckill:";

    /**
     * 用户信息 Redis Key
     */
    public static final String USER_INFO_KEY = REDIS_KEY_PREFIX + "user:%s";

    /**
     * 商品信息 Redis Key
     */
    public static final String PRODUCT_INFO_KEY = REDIS_KEY_PREFIX + "product:%s";

    /**
     * 秒杀活动 Redis Key
     */
    public static final String SECKILL_ACTIVITY_KEY = REDIS_KEY_PREFIX + "activity:%s";

    /**
     * 秒杀库存 Redis Key
     */
    public static final String SECKILL_STOCK_KEY = REDIS_KEY_PREFIX + "stock:%s";

    /**
     * 秒杀订单 Redis Key
     */
    public static final String SECKILL_ORDER_KEY = REDIS_KEY_PREFIX + "order:%s";

    /**
     * 用户限购 Key
     */
    public static final String USER_LIMIT_KEY = REDIS_KEY_PREFIX + "user_limit:%s:%s";

    /**
     * 秒杀队列
     */
    public static final String SECKILL_QUEUE = "seckill_queue";

    /**
     * JWT Token 过期时间 (分钟)
     */
    public static final long JWT_EXPIRE_MINUTES = 120L;

    /**
     * 验证码过期时间 (分钟)
     */
    public static final long CAPTCHA_EXPIRE_MINUTES = 5L;

    /**
     * 分布式锁过期时间 (秒)
     */
    public static final long LOCK_EXPIRE_SECONDS = 30L;

    /**
     * 成功状态码
     */
    public static final Integer SUCCESS_CODE = 200;

    /**
     * 失败状态码
     */
    public static final Integer ERROR_CODE = 500;

    /**
     * 未授权状态码
     */
    public static final Integer UNAUTHORIZED_CODE = 401;

    /**
     * 禁止访问状态码
     */
    public static final Integer FORBIDDEN_CODE = 403;

    /**
     * 未找到状态码
     */
    public static final Integer NOT_FOUND_CODE = 404;
}
