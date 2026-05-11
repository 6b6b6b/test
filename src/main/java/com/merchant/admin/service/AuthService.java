package com.merchant.admin.service;
import com.merchant.admin.dto.LoginDTO;
import com.merchant.admin.dto.LoginResult;

public interface AuthService {
    LoginResult login(LoginDTO dto);
}
