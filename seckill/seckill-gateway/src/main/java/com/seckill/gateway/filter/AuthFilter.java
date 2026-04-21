package com.seckill.gateway.filter;

import com.seckill.common.constants.SystemConstants;
import com.seckill.common.response.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * JWT 认证过滤器
 */
@Slf4j
@Component
public class AuthFilter implements GlobalFilter, Ordered {

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 白名单路径 (不需要认证)
     */
    private static final List<String> WHITE_LIST = Arrays.asList(
            "/api/user/login",
            "/api/user/register",
            "/api/user/captcha",
            "/api/product/list",
            "/api/product/detail/**",
            "/api/seckill/list",
            "/api/seckill/detail/**"
    );

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        
        // 检查是否在白名单中
        if (isWhiteList(path)) {
            log.debug("白名单路径，放行：{}", path);
            return chain.filter(exchange);
        }

        // 获取 Token
        String token = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        
        if (!StringUtils.hasText(token) || !token.startsWith("Bearer ")) {
            log.warn("Token 缺失或格式错误：{}", path);
            return unauthorized(exchange, "未授权访问，请先登录");
        }

        token = token.substring(7); // 移除 "Bearer " 前缀

        // 验证 Token
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(io.jsonwebtoken.security.Keys.secretBytes("seckill-secret-key-1234567890".getBytes()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            
            String userId = claims.getSubject();
            if (!StringUtils.hasText(userId)) {
                log.warn("Token 中用户 ID 为空");
                return unauthorized(exchange, "Token 无效");
            }

            // 检查 Redis 中是否有该 Token (用于实现登出功能)
            if (redisTemplate != null) {
                String redisKey = String.format(SystemConstants.USER_INFO_KEY, userId);
                Boolean exists = redisTemplate.hasKey(redisKey);
                if (Boolean.FALSE.equals(exists)) {
                    log.warn("用户已登出：{}", userId);
                    return unauthorized(exchange, "登录已过期，请重新登录");
                }
            }

            // 将用户信息传递到下游服务
            ServerWebExchange modifiedExchange = exchange.mutate()
                    .request(builder -> builder.header("X-User-Id", userId)
                            .header("X-Username", claims.get("username", String.class)))
                    .build();

            log.debug("认证通过，用户 ID: {}, 路径：{}", userId, path);
            return chain.filter(modifiedExchange);

        } catch (Exception e) {
            log.error("Token 验证失败：{}", e.getMessage());
            return unauthorized(exchange, "Token 无效或已过期");
        }
    }

    /**
     * 判断是否在白名单中
     */
    private boolean isWhiteList(String path) {
        for (String whitePath : WHITE_LIST) {
            if (pathMatcher.match(whitePath, path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 返回未授权响应
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");

        Result<Void> result = Result.error(SystemConstants.UNAUTHORIZED_CODE, message);
        
        try {
            byte[] bytes = objectMapper.writeValueAsString(result).getBytes(StandardCharsets.UTF_8);
            DataBuffer buffer = response.bufferFactory().wrap(bytes);
            return response.writeWith(Mono.just(buffer));
        } catch (Exception e) {
            log.error("序列化响应失败", e);
            return response.setComplete();
        }
    }

    @Override
    public int getOrder() {
        return -100; // 高优先级
    }
}
