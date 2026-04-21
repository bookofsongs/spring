package com.seckill.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seckill.common.response.Result;
import com.seckill.order.dto.OrderDTO;
import com.seckill.order.entity.Order;
import com.seckill.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderService orderService;
    
    /**
     * 根据 ID 查询订单
     */
    @GetMapping("/{id}")
    public Result<Order> getById(@PathVariable Long id) {
        Order order = orderService.getById(id);
        return Result.success(order);
    }
    
    /**
     * 根据订单号查询订单
     */
    @GetMapping("/no/{orderNo}")
    public Result<Order> getByOrderNo(@PathVariable String orderNo) {
        Order order = orderService.getByOrderNo(orderNo);
        return Result.success(order);
    }
    
    /**
     * 分页查询用户订单
     */
    @GetMapping("/user/{userId}")
    public Result<Page<Order>> pageByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<Order> page = orderService.pageByUser(userId, pageNum, pageSize);
        return Result.success(page);
    }
    
    /**
     * 创建订单
     */
    @PostMapping
    public Result<String> create(@RequestBody OrderDTO orderDTO) {
        String orderNo = orderService.create(orderDTO);
        return Result.success(orderNo);
    }
    
    /**
     * 取消订单
     */
    @PostMapping("/cancel/{orderNo}")
    public Result<Boolean> cancel(@PathVariable String orderNo) {
        boolean result = orderService.cancel(orderNo);
        return Result.success(result);
    }
    
    /**
     * 支付订单
     */
    @PostMapping("/pay/{orderNo}")
    public Result<Boolean> pay(@PathVariable String orderNo) {
        boolean result = orderService.pay(orderNo);
        return Result.success(result);
    }
}
