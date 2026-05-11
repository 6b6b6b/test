package com.merchant.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.merchant.admin.common.BizException;
import com.merchant.admin.dto.LoginDTO;
import com.merchant.admin.dto.LoginResult;
import com.merchant.admin.entity.Merchant;
import com.merchant.admin.entity.User;
import com.merchant.admin.mapper.MerchantMapper;
import com.merchant.admin.mapper.UserMapper;
import com.merchant.admin.security.JwtUtil;
import com.merchant.admin.service.AuthService;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(UserMapper userMapper, MerchantMapper merchantMapper, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.merchantMapper = merchantMapper;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResult login(LoginDTO dto) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, dto.getUsername()));
        if (user == null || user.getStatus() == 0) {
            throw new BizException(401, "用户名或密码错误");
        }
        if (!dto.getPassword().equals(user.getPassword())) {
            throw new BizException(401, "用户名或密码错误");
        }
        Merchant merchant = merchantMapper.selectById(user.getMerchantId());

        LoginResult result = new LoginResult();
        result.setToken(jwtUtil.generateToken(user.getId(), user.getMerchantId(), user.getRole()));
        result.setUserId(user.getId());
        result.setUsername(user.getUsername());
        result.setMerchantId(user.getMerchantId());
        result.setMerchantName(merchant != null ? merchant.getName() : "");
        return result;
    }
}
