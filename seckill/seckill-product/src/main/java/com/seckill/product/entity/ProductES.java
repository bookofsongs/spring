package com.seckill.product.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品 Elasticsearch 实体类
 */
@Data
@Document(indexName = "product")
public class ProductES implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 商品 ID
     */
    @Id
    private Long id;
    
    /**
     * 商品名称 (分词搜索)
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String name;
    
    /**
     * 商品描述
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String description;
    
    /**
     * 商品价格
     */
    @Field(type = FieldType.Double)
    private BigDecimal price;
    
    /**
     * 库存数量
     */
    @Field(type = FieldType.Integer)
    private Integer stock;
    
    /**
     * 商品图片 URL
     */
    @Field(type = FieldType.Keyword)
    private String imageUrl;
    
    /**
     * 分类 ID
     */
    @Field(type = FieldType.Long)
    private Long categoryId;
    
    /**
     * 分类名称
     */
    @Field(type = FieldType.Keyword)
    private String categoryName;
    
    /**
     * 品牌 ID
     */
    @Field(type = FieldType.Long)
    private Long brandId;
    
    /**
     * 品牌名称
     */
    @Field(type = FieldType.Keyword)
    private String brandName;
    
    /**
     * 销量
     */
    @Field(type = FieldType.Integer)
    private Integer sales;
    
    /**
     * 是否上架 0-下架 1-上架
     */
    @Field(type = FieldType.Integer)
    private Integer status;
}
