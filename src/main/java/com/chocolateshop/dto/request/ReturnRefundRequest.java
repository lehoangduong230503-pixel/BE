package com.chocolateshop.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ReturnRefundRequest {
    @NotBlank private String orderCode;
    @NotBlank private String reason;

    private BigDecimal refundAmount;
}
