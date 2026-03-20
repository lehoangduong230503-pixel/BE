package com.chocolateshop.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AddressResponse {
    private Integer id;
    private Integer shippingZoneId;
    private String cityName;
    private BigDecimal shippingFee;
    private String addressDetail;
    private Boolean isDefault;
}
