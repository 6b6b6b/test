package com.merchant.admin.controller;

import com.merchant.admin.common.Result;
import com.merchant.admin.dto.LoginDTO;
import com.merchant.admin.dto.LoginResult;
import com.merchant.admin.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<LoginResult> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }
}
