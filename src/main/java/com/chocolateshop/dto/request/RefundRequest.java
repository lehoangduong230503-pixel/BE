package com.chocolateshop.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RefundRequest {

    @NotNull
    private Integer orderId;

    @NotBlank
    private String reason;

    private BigDecimal refundAmount;
}
