package com.chocolateshop.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ShippingZoneResponse {
    private Integer id;
    private String cityName;
    private BigDecimal fee;
    private String distanceGroup;
}
