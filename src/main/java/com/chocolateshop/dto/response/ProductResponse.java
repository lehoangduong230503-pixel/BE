package com.chocolateshop.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductResponse {
    private Integer id;
    private String sku;
    private String name;
    private String description;
    private BigDecimal price;
    private String mainImage;
    private Integer weight;
    private Integer soldCount;
    private Integer totalStock;
    private Integer cacaoPercent;
    private String storageCondition;
    private String categoryName;
    private String originCountry;
    private String brandName;
    private Boolean isActive;
}
