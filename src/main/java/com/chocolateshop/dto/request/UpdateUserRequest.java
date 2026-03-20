package com.chocolateshop.dto.request;

import lombok.*;

@Getter @Setter
public class UpdateUserRequest {
    private String fullName;
    private String phone;
}
