package com.seckill.seckill.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 秒杀请求 DTO
 */
@Data
public class SeckillRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 用户 ID
     */
    private Long userId;
    
    /**
     * 秒杀活动 ID
     */
    private Long seckillId;
    
    /**
     * 购买数量
     */
    private Integer quantity;
}
