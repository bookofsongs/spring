package com.seckill.product.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seckill.product.dto.ProductDTO;
import com.seckill.product.entity.Product;

import java.util.List;

/**
 * 商品服务接口
 */
public interface ProductService {
    
    /**
     * 根据 ID 查询商品
     * @param id 商品 ID
     * @return 商品信息
     */
    ProductDTO getById(Long id);
    
    /**
     * 查询所有商品
     * @return 商品列表
     */
    List<ProductDTO> list();
    
    /**
     * 分页查询商品
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页结果
     */
    Page<ProductDTO> page(int pageNum, int pageSize);
    
    /**
     * 创建商品
     * @param productDTO 商品信息
     * @return 是否成功
     */
    boolean create(ProductDTO productDTO);
    
    /**
     * 更新商品
     * @param productDTO 商品信息
     * @return 是否成功
     */
    boolean update(ProductDTO productDTO);
    
    /**
     * 删除商品
     * @param id 商品 ID
     * @return 是否成功
     */
    boolean delete(Long id);
    
    /**
     * 扣减库存
     * @param productId 商品 ID
     * @param quantity 数量
     * @return 是否成功
     */
    boolean decreaseStock(Long productId, Integer quantity);
    
    /**
     * 增加库存
     * @param productId 商品 ID
     * @param quantity 数量
     * @return 是否成功
     */
    boolean increaseStock(Long productId, Integer quantity);
}
