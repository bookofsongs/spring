package com.seckill.product.controller;

import com.seckill.common.response.Result;
import com.seckill.product.entity.ProductES;
import com.seckill.product.service.ProductSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 商品搜索控制器
 */
@RestController
@RequestMapping("/product/search")
@RequiredArgsConstructor
public class ProductSearchController {
    
    private final ProductSearchService productSearchService;
    
    /**
     * 关键词搜索商品
     */
    @GetMapping("/search")
    public Result<Page<ProductES>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("sales").descending());
        Page<ProductES> result = productSearchService.search(keyword, pageable);
        return Result.success(result);
    }
    
    /**
     * 高级搜索
     */
    @GetMapping("/advanced")
    public Result<Page<ProductES>> advancedSearch(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("sales").descending());
        Page<ProductES> result = productSearchService.advancedSearch(
                keyword, categoryId, brandId, minPrice, maxPrice, pageable);
        return Result.success(result);
    }
    
    /**
     * 同步商品到 ES
     */
    @PostMapping("/sync/{id}")
    public Result<Boolean> syncToES(@PathVariable Long id) {
        // 实际场景中需要从数据库查询商品并转换为 ProductES
        // 这里仅做示例
        return Result.success(true);
    }
}
