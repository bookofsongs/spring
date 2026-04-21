package com.seckill.product.service.impl;

import com.seckill.common.exception.BusinessException;
import com.seckill.common.enums.ResponseCodeEnum;
import com.seckill.product.entity.ProductES;
import com.seckill.product.service.ProductSearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Elasticsearch 商品搜索服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductSearchServiceImpl implements ProductSearchService {
    
    private final ElasticsearchRestTemplate elasticsearchRestTemplate;
    
    @Override
    public void save(ProductES productES) {
        elasticsearchRestTemplate.save(productES);
        log.info("保存商品到 ES: {}", productES.getId());
    }
    
    @Override
    public void saveAll(List<ProductES> productESList) {
        elasticsearchRestTemplate.save(productESList);
        log.info("批量保存商品到 ES，数量：{}", productESList.size());
    }
    
    @Override
    public void delete(Long id) {
        elasticsearchRestTemplate.delete(String.valueOf(id), ProductES.class);
        log.info("从 ES 删除商品：{}", id);
    }
    
    @Override
    public ProductES getById(Long id) {
        ProductES productES = elasticsearchRestTemplate.get(String.valueOf(id), ProductES.class);
        if (productES == null) {
            throw new BusinessException(ResponseCodeEnum.NOT_FOUND, "商品不存在");
        }
        return productES;
    }
    
    @Override
    public Page<ProductES> search(String keyword, Pageable pageable) {
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(QueryBuilders.multiMatchQuery(keyword, "name", "description"))
                .withPageable(pageable)
                .build();
        
        SearchHits<ProductES> searchHits = elasticsearchRestTemplate.search(searchQuery, ProductES.class);
        List<ProductES> products = searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
        
        return new org.springframework.data.domain.PageImpl<>(products, pageable, searchHits.getTotalHits());
    }
    
    @Override
    public Page<ProductES> advancedSearch(
            String keyword,
            Long categoryId,
            Long brandId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable) {
        
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        
        // 关键词查询
        if (keyword != null && !keyword.trim().isEmpty()) {
            boolQuery.must(QueryBuilders.multiMatchQuery(keyword, "name", "description"));
        }
        
        // 分类过滤
        if (categoryId != null) {
            boolQuery.filter(QueryBuilders.termQuery("categoryId", categoryId));
        }
        
        // 品牌过滤
        if (brandId != null) {
            boolQuery.filter(QueryBuilders.termQuery("brandId", brandId));
        }
        
        // 价格范围过滤
        if (minPrice != null || maxPrice != null) {
            BoolQueryBuilder priceQuery = QueryBuilders.boolQuery();
            if (minPrice != null) {
                priceQuery.must(QueryBuilders.rangeQuery("price").gte(minPrice.doubleValue()));
            }
            if (maxPrice != null) {
                priceQuery.must(QueryBuilders.rangeQuery("price").lte(maxPrice.doubleValue()));
            }
            boolQuery.filter(priceQuery);
        }
        
        // 只查询上架商品
        boolQuery.filter(QueryBuilders.termQuery("status", 1));
        
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQuery)
                .withPageable(pageable)
                .build();
        
        SearchHits<ProductES> searchHits = elasticsearchRestTemplate.search(searchQuery, ProductES.class);
        List<ProductES> products = searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
        
        return new org.springframework.data.domain.PageImpl<>(products, pageable, searchHits.getTotalHits());
    }
}
