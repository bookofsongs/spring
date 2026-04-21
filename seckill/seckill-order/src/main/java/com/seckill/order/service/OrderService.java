package com.seckill.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seckill.order.dto.OrderDTO;
import com.seckill.order.entity.Order;

/**
 * 订单服务接口
 */
public interface OrderService {
    
    /**
     * 根据 ID 查询订单
     * @param id 订单 ID
     * @return 订单信息
     */
    Order getById(Long id);
    
    /**
     * 根据订单号查询订单
     * @param orderNo 订单号
     * @return 订单信息
     */
    Order getByOrderNo(String orderNo);
    
    /**
     * 分页查询用户订单
     * @param userId 用户 ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    Page<Order> pageByUser(Long userId, int pageNum, int pageSize);
    
    /**
     * 创建订单
     * @param orderDTO 订单信息
     * @return 订单号
     */
    String create(OrderDTO orderDTO);
    
    /**
     * 取消订单
     * @param orderNo 订单号
     * @return 是否成功
     */
    boolean cancel(String orderNo);
    
    /**
     * 支付订单
     * @param orderNo 订单号
     * @return 是否成功
     */
    boolean pay(String orderNo);
}
