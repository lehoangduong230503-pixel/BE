package com.chocolateshop.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InventoryBatchResponse {
    private Integer id;
    private Integer productId;
    private String productName;
    private String batchCode;
    private LocalDateTime importDate;
    private LocalDateTime manufactureDate;
    private LocalDateTime expiryDate;
    private Integer importQuantity;
    private Integer currentQuantity;
    private String status;
    private boolean expiringSoon;
}
