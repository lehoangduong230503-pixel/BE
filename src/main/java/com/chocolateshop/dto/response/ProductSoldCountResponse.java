package com.chocolateshop.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductSoldCountResponse {
    private Integer productId;
    private String productName;
    private Long totalSold;
}
