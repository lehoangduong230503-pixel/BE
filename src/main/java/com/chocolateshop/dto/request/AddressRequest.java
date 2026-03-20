package com.chocolateshop.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter
public class AddressRequest {
    @NotNull(message = "Vui lòng chọn tỉnh/thành phố")
    private Integer shippingZoneId;

    @NotBlank(message = "Địa chỉ chi tiết không được để trống")
    private String addressDetail;

    private Boolean isDefault = false;
}
