package com.seckill.seckill.controller;

import com.seckill.common.response.Result;
import com.seckill.seckill.dto.SeckillRequest;
import com.seckill.seckill.service.SeckillService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 秒杀控制器
 */
@RestController
@RequestMapping("/seckill")
@RequiredArgsConstructor
public class SeckillController {
    
    private final SeckillService seckillService;
    
    /**
     * 执行秒杀
     */
    @PostMapping("/execute")
    public Result<String> execute(@RequestBody SeckillRequest request) {
        String orderNo = seckillService.execute(request);
        return Result.success(orderNo);
    }
    
    /**
     * 查询秒杀结果
     */
    @GetMapping("/result/{userId}/{seckillId}")
    public Result<String> getResult(
            @PathVariable Long userId,
            @PathVariable Long seckillId) {
        String result = seckillService.getResult(userId, seckillId);
        return Result.success(result);
    }
}
