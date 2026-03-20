package com.chocolateshop.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter
public class CreateStaffRequest {
    @NotBlank @Size(min = 4, max = 50)
    private String username;

    @NotBlank @Size(min = 6)
    private String password;

    @NotBlank
    private String fullName;

    @NotBlank @Email
    private String email;

    private String phone;
}
