package com.merchant.admin.dto;
import lombok.Data;

@Data
public class LoginResult {
    private String token;
    private Long userId;
    private String username;
    private Long merchantId;
    private String merchantName;
}
