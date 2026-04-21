package com.seckill.seckill.service.impl;

import cn.hutool.core.util.IdUtil;
import com.seckill.common.exception.BusinessException;
import com.seckill.common.enums.ResponseCodeEnum;
import com.seckill.seckill.dto.SeckillRequest;
import com.seckill.seckill.service.SeckillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * 秒杀服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SeckillServiceImpl implements SeckillService {
    
    private final StringRedisTemplate redisTemplate;
    private final RocketMQTemplate rocketMQTemplate;
    
    private static final String SECKILL_STOCK_KEY = "seckill:stock:";
    private static final String SECKILL_USER_KEY = "seckill:user:";
    private static final String SECKILL_RESULT_KEY = "seckill:result:";
    private static final String SECKILL_LOCK_KEY = "seckill:lock:";
    
    // Lua 脚本：预减库存 + 用户限购检查
    private static final String SECKILL_SCRIPT = """
        local stockKey = KEYS[1]
        local userKey = KEYS[2]
        local userId = ARGV[1]
        local quantity = tonumber(ARGV[2])
        local limitPerUser = tonumber(ARGV[3])
        
        -- 检查用户是否已经购买过
        if redis.call('GET', userKey) ~= false then
            return -1  -- 重复购买
        end
        
        -- 检查库存是否足够
        local stock = tonumber(redis.call('GET', stockKey))
        if stock == nil or stock < quantity then
            return 0  -- 库存不足
        end
        
        -- 预减库存
        redis.call('DECRBY', stockKey, quantity)
        
        -- 记录用户购买信息
        redis.call('SET', userKey, userId)
        redis.call('EXPIRE', userKey, 3600)
        
        return 1  -- 成功
        """;
    
    @Override
    public String execute(SeckillRequest request) {
        Long userId = request.getUserId();
        Long seckillId = request.getSeckillId();
        Integer quantity = request.getQuantity();
        
        String stockKey = SECKILL_STOCK_KEY + seckillId;
        String userKey = SECKILL_USER_KEY + seckillId + ":" + userId;
        
        // 执行 Lua 脚本进行原子操作
        DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>(SECKILL_SCRIPT, Long.class);
        Long result = redisTemplate.execute(
                redisScript,
                Arrays.asList(stockKey, userKey),
                String.valueOf(userId),
                String.valueOf(quantity),
                "1"  // 每人限购 1 个，实际应从数据库获取
        );
        
        if (result == -1) {
            throw new BusinessException(ResponseCodeEnum.BAD_REQUEST, "您已经购买过该商品");
        }
        
        if (result == 0) {
            throw new BusinessException(ResponseCodeEnum.STOCK_NOT_ENOUGH, "秒杀失败，库存不足");
        }
        
        // 生成秒杀订单号
        String orderNo = IdUtil.getSnowflakeNextIdStr();
        
        // 将秒杀结果存入 Redis，用于异步查询
        String resultKey = SECKILL_RESULT_KEY + userId + ":" + seckillId;
        redisTemplate.opsForValue().set(resultKey, orderNo, 30, TimeUnit.MINUTES);
        
        // 发送消息到 RocketMQ，异步创建订单
        SeckillMessage message = new SeckillMessage(userId, seckillId, quantity, orderNo);
        rocketMQTemplate.send("seckill-order-topic", MessageBuilder.withPayload(message).build());
        
        log.info("秒杀请求已接收，用户 ID: {}, 活动 ID: {}, 订单号：{}", userId, seckillId, orderNo);
        
        return orderNo;
    }
    
    @Override
    public String getResult(Long userId, Long seckillId) {
        String resultKey = SECKILL_RESULT_KEY + userId + ":" + seckillId;
        String orderNo = redisTemplate.opsForValue().get(resultKey);
        
        if (orderNo == null) {
            return "排队中...";
        }
        
        return orderNo;
    }
    
    /**
     * 秒杀消息 DTO
     */
    private static class SeckillMessage {
        private final Long userId;
        private final Long seckillId;
        private final Integer quantity;
        private final String orderNo;
        
        public SeckillMessage(Long userId, Long seckillId, Integer quantity, String orderNo) {
            this.userId = userId;
            this.seckillId = seckillId;
            this.quantity = quantity;
            this.orderNo = orderNo;
        }
        
        public Long getUserId() { return userId; }
        public Long getSeckillId() { return seckillId; }
        public Integer getQuantity() { return quantity; }
        public String getOrderNo() { return orderNo; }
    }
}
