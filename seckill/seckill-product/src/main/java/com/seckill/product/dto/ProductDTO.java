package com.seckill.product.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品 DTO
 */
@Data
public class ProductDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 商品 ID
     */
    private Long id;
    
    /**
     * 商品名称
     */
    private String name;
    
    /**
     * 商品描述
     */
    private String description;
    
    /**
     * 商品价格
     */
    private BigDecimal price;
    
    /**
     * 库存数量
     */
    private Integer stock;
    
    /**
     * 商品图片 URL
     */
    private String imageUrl;
    
    /**
     * 分类 ID
     */
    private Long categoryId;
    
    /**
     * 品牌 ID
     */
    private Long brandId;
}
