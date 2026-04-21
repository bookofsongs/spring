package com.seckill.user.service;

import com.seckill.common.response.Result;
import com.seckill.user.dto.LoginDTO;
import com.seckill.user.dto.RegisterDTO;
import com.seckill.user.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     */
    Result<Void> register(RegisterDTO registerDTO);

    /**
     * 用户登录
     */
    Result<String> login(LoginDTO loginDTO);

    /**
     * 获取验证码
     */
    Result<String> getCaptcha();

    /**
     * 根据 ID 查询用户
     */
    User getUserById(Long userId);

    /**
     * 退出登录
     */
    Result<Void> logout(String token);
}
