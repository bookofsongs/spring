package com.seckill.order.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seckill.common.exception.BusinessException;
import com.seckill.common.enums.ResponseCodeEnum;
import com.seckill.order.dto.OrderDTO;
import com.seckill.order.entity.Order;
import com.seckill.order.mapper.OrderMapper;
import com.seckill.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * 订单服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    
    private final OrderMapper orderMapper;
    private final StringRedisTemplate redisTemplate;
    private final RocketMQTemplate rocketMQTemplate;
    
    private static final String ORDER_STOCK_KEY = "order:stock:";
    private static final String ORDER_TIMEOUT_KEY = "order:timeout:";
    private static final long ORDER_TIMEOUT_MINUTES = 30L;
    
    @Override
    public Order getById(Long id) {
        return orderMapper.selectById(id);
    }
    
    @Override
    public Order getByOrderNo(String orderNo) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        return orderMapper.selectOne(wrapper);
    }
    
    @Override
    public Page<Order> pageByUser(Long userId, int pageNum, int pageSize) {
        Page<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId)
               .orderByDesc(Order::getCreateTime);
        return orderMapper.selectPage(page, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String create(OrderDTO orderDTO) {
        // 生成订单号
        String orderNo = IdUtil.getSnowflakeNextIdStr();
        
        // 获取商品信息 (实际场景通过 Feign 调用商品服务)
        BigDecimal productPrice = BigDecimal.valueOf(100.00);
        String productName = "测试商品";
        
        // 计算总金额
        BigDecimal totalAmount = productPrice.multiply(BigDecimal.valueOf(orderDTO.getQuantity()));
        
        // 创建订单
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(orderDTO.getUserId());
        order.setProductId(orderDTO.getProductId());
        order.setProductName(productName);
        order.setProductPrice(productPrice);
        order.setQuantity(orderDTO.getQuantity());
        order.setTotalAmount(totalAmount);
        order.setStatus(0); // 待支付
        order.setSeckillId(orderDTO.getSeckillId());
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        int result = orderMapper.insert(order);
        if (result <= 0) {
            throw new BusinessException(ResponseCodeEnum.ERROR, "创建订单失败");
        }
        
        // 将订单信息存入 Redis，设置过期时间用于超时取消
        String timeoutKey = ORDER_TIMEOUT_KEY + orderNo;
        redisTemplate.opsForValue().set(timeoutKey, orderNo, ORDER_TIMEOUT_MINUTES, TimeUnit.MINUTES);
        
        // 发送延迟消息用于超时取消订单 (实际场景使用 RocketMQ 延迟消息)
        log.info("订单创建成功，订单号：{}", orderNo);
        
        return orderNo;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancel(String orderNo) {
        Order order = getByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ResponseCodeEnum.NOT_FOUND, "订单不存在");
        }
        
        if (order.getStatus() != 0) {
            throw new BusinessException(ResponseCodeEnum.BAD_REQUEST, "订单状态不允许取消");
        }
        
        // 更新订单状态为已取消
        order.setStatus(4);
        order.setCancelTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        int result = orderMapper.updateById(order);
        if (result <= 0) {
            throw new BusinessException(ResponseCodeEnum.ERROR, "取消订单失败");
        }
        
        // 删除 Redis 中的超时键
        String timeoutKey = ORDER_TIMEOUT_KEY + orderNo;
        redisTemplate.delete(timeoutKey);
        
        // 恢复库存 (实际场景需要调用商品服务)
        log.info("订单取消成功，订单号：{}", orderNo);
        
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean pay(String orderNo) {
        Order order = getByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(ResponseCodeEnum.NOT_FOUND, "订单不存在");
        }
        
        if (order.getStatus() != 0) {
            throw new BusinessException(ResponseCodeEnum.BAD_REQUEST, "订单状态不允许支付");
        }
        
        // 更新订单状态为已支付
        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        int result = orderMapper.updateById(order);
        if (result <= 0) {
            throw new BusinessException(ResponseCodeEnum.ERROR, "支付订单失败");
        }
        
        // 删除 Redis 中的超时键
        String timeoutKey = ORDER_TIMEOUT_KEY + orderNo;
        redisTemplate.delete(timeoutKey);
        
        log.info("订单支付成功，订单号：{}", orderNo);
        
        return true;
    }
}
