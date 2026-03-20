package com.chocolateshop.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter
public class CartItemRequest {
    @NotNull private Integer productId;
    @NotNull @Min(1) private Integer quantity;
}
