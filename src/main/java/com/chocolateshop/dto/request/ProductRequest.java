package com.chocolateshop.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ProductRequest {
    private String sku;
    @NotBlank private String name;
    private String description;

    @NotNull @DecimalMin("0.01")
    private BigDecimal price;

    private String mainImage;
    private Integer weight;
    private Integer cacaoPercent;
    private String storageCondition;
    private Integer categoryId;
    private Integer originId;
    private Integer brandId;
    private Boolean isActive = true;
}