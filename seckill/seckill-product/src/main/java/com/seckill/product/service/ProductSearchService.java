package com.seckill.product.service;

import com.seckill.product.entity.ProductES;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Elasticsearch 商品搜索服务接口
 */
public interface ProductSearchService {
    
    /**
     * 保存商品到 ES
     * @param productES 商品信息
     */
    void save(ProductES productES);
    
    /**
     * 批量保存商品到 ES
     * @param productESList 商品列表
     */
    void saveAll(List<ProductES> productESList);
    
    /**
     * 从 ES 删除商品
     * @param id 商品 ID
     */
    void delete(Long id);
    
    /**
     * 根据 ID 查询商品
     * @param id 商品 ID
     * @return 商品信息
     */
    ProductES getById(Long id);
    
    /**
     * 关键词搜索商品
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 分页结果
     */
    Page<ProductES> search(String keyword, Pageable pageable);
    
    /**
     * 高级搜索
     * @param keyword 关键词
     * @param categoryId 分类 ID
     * @param brandId 品牌 ID
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param pageable 分页参数
     * @return 分页结果
     */
    Page<ProductES> advancedSearch(
            String keyword,
            Long categoryId,
            Long brandId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable);
}
