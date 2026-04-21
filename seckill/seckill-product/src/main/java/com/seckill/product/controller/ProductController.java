package com.seckill.product.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seckill.common.response.Result;
import com.seckill.product.dto.ProductDTO;
import com.seckill.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器
 */
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {
    
    private final ProductService productService;
    
    /**
     * 根据 ID 查询商品
     */
    @GetMapping("/{id}")
    public Result<ProductDTO> getById(@PathVariable Long id) {
        ProductDTO dto = productService.getById(id);
        return Result.success(dto);
    }
    
    /**
     * 查询所有商品
     */
    @GetMapping("/list")
    public Result<List<ProductDTO>> list() {
        List<ProductDTO> list = productService.list();
        return Result.success(list);
    }
    
    /**
     * 分页查询商品
     */
    @GetMapping("/page")
    public Result<Page<ProductDTO>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<ProductDTO> page = productService.page(pageNum, pageSize);
        return Result.success(page);
    }
    
    /**
     * 创建商品
     */
    @PostMapping
    public Result<Boolean> create(@RequestBody ProductDTO productDTO) {
        boolean result = productService.create(productDTO);
        return Result.success(result);
    }
    
    /**
     * 更新商品
     */
    @PutMapping
    public Result<Boolean> update(@RequestBody ProductDTO productDTO) {
        boolean result = productService.update(productDTO);
        return Result.success(result);
    }
    
    /**
     * 删除商品
     */
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean result = productService.delete(id);
        return Result.success(result);
    }
    
    /**
     * 扣减库存
     */
    @PostMapping("/stock/decrease")
    public Result<Boolean> decreaseStock(
            @RequestParam Long productId,
            @RequestParam Integer quantity) {
        boolean result = productService.decreaseStock(productId, quantity);
        return Result.success(result);
    }
    
    /**
     * 增加库存
     */
    @PostMapping("/stock/increase")
    public Result<Boolean> increaseStock(
            @RequestParam Long productId,
            @RequestParam Integer quantity) {
        boolean result = productService.increaseStock(productId, quantity);
        return Result.success(result);
    }
}
