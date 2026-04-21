package com.seckill.seckill.service;

import com.seckill.seckill.dto.SeckillRequest;

/**
 * 秒杀服务接口
 */
public interface SeckillService {
    
    /**
     * 执行秒杀
     * @param request 秒杀请求
     * @return 订单号
     */
    String execute(SeckillRequest request);
    
    /**
     * 查询秒杀结果
     * @param userId 用户 ID
     * @param seckillId 秒杀活动 ID
     * @return 订单号或状态信息
     */
    String getResult(Long userId, Long seckillId);
}
