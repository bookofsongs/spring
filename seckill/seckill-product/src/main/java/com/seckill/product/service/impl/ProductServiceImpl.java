package com.seckill.product.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.seckill.common.exception.BusinessException;
import com.seckill.common.enums.ResponseCodeEnum;
import com.seckill.product.dto.ProductDTO;
import com.seckill.product.entity.Product;
import com.seckill.product.mapper.ProductMapper;
import com.seckill.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 商品服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    
    private final ProductMapper productMapper;
    private final StringRedisTemplate redisTemplate;
    
    private static final String PRODUCT_STOCK_KEY = "product:stock:";
    
    @Override
    public ProductDTO getById(Long id) {
        // 先从 Redis 缓存查询
        String cacheKey = "product:" + id;
        String json = redisTemplate.opsForValue().get(cacheKey);
        if (json != null) {
            return BeanUtil.jsonToBean(json, ProductDTO.class);
        }
        
        // 从数据库查询
        Product product = productMapper.selectById(id);
        if (product == null || product.getDeleted() == 1) {
            throw new BusinessException(ResponseCodeEnum.NOT_FOUND, "商品不存在");
        }
        
        ProductDTO dto = BeanUtil.copyProperties(product, ProductDTO.class);
        
        // 写入缓存，设置过期时间 30 分钟
        redisTemplate.opsForValue().set(cacheKey, BeanUtil.beanToJson(dto), 30, TimeUnit.MINUTES);
        
        return dto;
    }
    
    @Override
    public List<ProductDTO> list() {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getDeleted, 0);
        List<Product> products = productMapper.selectList(wrapper);
        return BeanUtil.copyToList(products, ProductDTO.class);
    }
    
    @Override
    public Page<ProductDTO> page(int pageNum, int pageSize) {
        Page<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getDeleted, 0);
        Page<Product> productPage = productMapper.selectPage(page, wrapper);
        
        Page<ProductDTO> dtoPage = new Page<>(pageNum, pageSize, productPage.getTotal());
        dtoPage.setRecords(BeanUtil.copyToList(productPage.getRecords(), ProductDTO.class));
        return dtoPage;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean create(ProductDTO productDTO) {
        Product product = BeanUtil.copyProperties(productDTO, Product.class);
        product.setDeleted(0);
        int result = productMapper.insert(product);
        
        // 同步库存到 Redis
        if (result > 0 && productDTO.getStock() != null) {
            String stockKey = PRODUCT_STOCK_KEY + product.getId();
            redisTemplate.opsForValue().set(stockKey, String.valueOf(productDTO.getStock()));
        }
        
        return result > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean update(ProductDTO productDTO) {
        if (productDTO.getId() == null) {
            throw new BusinessException(ResponseCodeEnum.BAD_REQUEST, "商品 ID 不能为空");
        }
        
        Product product = BeanUtil.copyProperties(productDTO, Product.class);
        int result = productMapper.updateById(product);
        
        // 更新缓存
        if (result > 0) {
            String cacheKey = "product:" + productDTO.getId();
            redisTemplate.delete(cacheKey);
            
            // 更新 Redis 库存
            if (productDTO.getStock() != null) {
                String stockKey = PRODUCT_STOCK_KEY + productDTO.getId();
                redisTemplate.opsForValue().set(stockKey, String.valueOf(productDTO.getStock()));
            }
        }
        
        return result > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException(ResponseCodeEnum.NOT_FOUND, "商品不存在");
        }
        
        // 逻辑删除
        product.setDeleted(1);
        int result = productMapper.updateById(product);
        
        // 删除缓存
        if (result > 0) {
            String cacheKey = "product:" + id;
            String stockKey = PRODUCT_STOCK_KEY + id;
            redisTemplate.delete(cacheKey);
            redisTemplate.delete(stockKey);
        }
        
        return result > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean decreaseStock(Long productId, Integer quantity) {
        // 使用 Redis 预减库存
        String stockKey = PRODUCT_STOCK_KEY + productId;
        Long stock = redisTemplate.opsForValue().decrement(stockKey, quantity);
        
        if (stock != null && stock < 0) {
            // 库存不足，回滚
            redisTemplate.opsForValue().increment(stockKey, quantity);
            throw new BusinessException(ResponseCodeEnum.STOCK_NOT_ENOUGH, "库存不足");
        }
        
        // 更新数据库库存
        Product product = productMapper.selectById(productId);
        if (product == null || product.getStock() < quantity) {
            // 回滚 Redis 库存
            redisTemplate.opsForValue().increment(stockKey, quantity);
            throw new BusinessException(ResponseCodeEnum.STOCK_NOT_ENOUGH, "库存不足");
        }
        
        product.setStock(product.getStock() - quantity);
        int result = productMapper.updateById(product);
        
        return result > 0;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean increaseStock(Long productId, Integer quantity) {
        // 增加 Redis 库存
        String stockKey = PRODUCT_STOCK_KEY + productId;
        redisTemplate.opsForValue().increment(stockKey, quantity);
        
        // 更新数据库库存
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(ResponseCodeEnum.NOT_FOUND, "商品不存在");
        }
        
        product.setStock(product.getStock() + quantity);
        int result = productMapper.updateById(product);
        
        return result > 0;
    }
}
