package com.seckill.user.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.seckill.common.constants.SystemConstants;
import com.seckill.common.enums.ResponseCodeEnum;
import com.seckill.common.exception.BusinessException;
import com.seckill.common.response.Result;
import com.seckill.user.dto.LoginDTO;
import com.seckill.user.dto.RegisterDTO;
import com.seckill.user.entity.User;
import com.seckill.user.mapper.UserMapper;
import com.seckill.user.service.UserService;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${jwt.secret:seckill-secret-key-1234567890}")
    private String jwtSecret;

    @Value("${jwt.expire-minutes:120}")
    private long jwtExpireMinutes;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> register(RegisterDTO registerDTO) {
        // 验证验证码
        String captchaKey = registerDTO.getCaptchaKey();
        if (!StringUtils.hasText(captchaKey)) {
            throw BusinessException.of(ResponseCodeEnum.PARAM_ERROR, "验证码 key 不能为空");
        }

        String redisCaptcha = (String) redisTemplate.opsForValue().get("captcha:" + captchaKey);
        if (!StringUtils.hasText(redisCaptcha)) {
            throw BusinessException.of(ResponseCodeEnum.CAPTCHA_EXPIRED);
        }

        if (!redisCaptcha.equalsIgnoreCase(registerDTO.getCaptcha())) {
            throw BusinessException.of(ResponseCodeEnum.CAPTCHA_ERROR);
        }

        // 删除验证码
        redisTemplate.delete("captcha:" + captchaKey);

        // 检查用户名是否存在
        User existUser = userMapper.selectByUsername(registerDTO.getUsername());
        if (existUser != null) {
            throw BusinessException.of(ResponseCodeEnum.USER_ALREADY_EXIST);
        }

        // 检查手机号是否存在
        if (StringUtils.hasText(registerDTO.getPhone())) {
            User existPhoneUser = userMapper.selectByPhone(registerDTO.getPhone());
            if (existPhoneUser != null) {
                throw BusinessException.of(ResponseCodeEnum.USER_ALREADY_EXIST, "手机号已被注册");
            }
        }

        // 创建用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(BCrypt.hashpw(registerDTO.getPassword()));
        user.setPhone(registerDTO.getPhone());
        user.setStatus(1);
        user.setGender(2); // 默认未知
        user.setNickname(registerDTO.getUsername());

        int insert = userMapper.insert(user);
        if (insert <= 0) {
            throw BusinessException.of(ResponseCodeEnum.ERROR, "注册失败");
        }

        log.info("用户注册成功：{}", user.getUsername());
        return Result.success("注册成功");
    }

    @Override
    public Result<String> login(LoginDTO loginDTO) {
        // 验证验证码
        String captchaKey = loginDTO.getCaptchaKey();
        if (StringUtils.hasText(captchaKey)) {
            String redisCaptcha = (String) redisTemplate.opsForValue().get("captcha:" + captchaKey);
            if (!StringUtils.hasText(redisCaptcha)) {
                throw BusinessException.of(ResponseCodeEnum.CAPTCHA_EXPIRED);
            }
            if (!redisCaptcha.equalsIgnoreCase(loginDTO.getCaptcha())) {
                throw BusinessException.of(ResponseCodeEnum.CAPTCHA_ERROR);
            }
            // 删除验证码
            redisTemplate.delete("captcha:" + captchaKey);
        }

        // 查询用户
        User user = userMapper.selectByUsername(loginDTO.getUsername());
        if (user == null) {
            // 尝试用手机号查询
            user = userMapper.selectByPhone(loginDTO.getUsername());
        }

        if (user == null) {
            throw BusinessException.of(ResponseCodeEnum.USER_NOT_EXIST);
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw BusinessException.of(ResponseCodeEnum.FORBIDDEN, "账号已被禁用");
        }

        // 验证密码
        if (!BCrypt.checkpw(loginDTO.getPassword(), user.getPassword())) {
            throw BusinessException.of(ResponseCodeEnum.PASSWORD_ERROR);
        }

        // 生成 JWT Token
        String token = Jwts.builder()
                .subject(String.valueOf(user.getUserId()))
                .claim("username", user.getUsername())
                .claim("phone", user.getPhone())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtExpireMinutes * 60 * 1000L))
                .signWith(io.jsonwebtoken.security.Keys.secretBytes(jwtSecret.getBytes()))
                .compact();

        // 将用户信息存入 Redis (用于登出和 token 校验)
        String redisKey = String.format(SystemConstants.USER_INFO_KEY, user.getUserId());
        redisTemplate.opsForValue().set(redisKey, user, Duration.ofMinutes(jwtExpireMinutes));

        log.info("用户登录成功：{}, userId: {}", user.getUsername(), user.getUserId());
        return Result.success(token);
    }

    @Override
    public Result<String> getCaptcha() {
        String captcha = RandomUtil.randomNumbers(4);
        String captchaKey = UUID.randomUUID().toString().replace("-", "");

        // 存入 Redis，5 分钟过期
        String redisKey = "captcha:" + captchaKey;
        redisTemplate.opsForValue().set(redisKey, captcha, SystemConstants.CAPTCHA_EXPIRE_MINUTES, TimeUnit.MINUTES);

        log.debug("生成验证码：{}, key: {}", captcha, captchaKey);
        return Result.success(captchaKey);
    }

    @Override
    public User getUserById(Long userId) {
        return userMapper.selectById(userId);
    }

    @Override
    public Result<Void> logout(String token) {
        try {
            // 解析 token 获取 userId
            var claims = Jwts.parser()
                    .verifyWith(io.jsonwebtoken.security.Keys.secretBytes(jwtSecret.getBytes()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String userId = claims.getSubject();
            if (StringUtils.hasText(userId)) {
                String redisKey = String.format(SystemConstants.USER_INFO_KEY, userId);
                redisTemplate.delete(redisKey);
                log.info("用户退出登录：userId: {}", userId);
            }
        } catch (Exception e) {
            log.error("退出登录失败：{}", e.getMessage());
        }

        return Result.success("退出成功");
    }
}
