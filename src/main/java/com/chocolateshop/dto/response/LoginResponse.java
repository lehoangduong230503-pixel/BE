package com.chocolateshop.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String token;
    @Builder.Default
    private String tokenType = "Bearer";
    private Integer userId;
    private String username;
    private String fullName;
    private String role;
}
