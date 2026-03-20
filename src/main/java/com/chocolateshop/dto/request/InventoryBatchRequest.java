package com.chocolateshop.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter
public class InventoryBatchRequest {
    @NotNull private Integer productId;
    @NotBlank private String batchCode;

    @NotNull private LocalDateTime importDate;
    @NotNull private LocalDateTime manufactureDate;
    @NotNull private LocalDateTime expiryDate;

    @NotNull @Min(1) private Integer importQuantity;
}
