package com.chocolateshop.dto.request;

import com.chocolateshop.enums.PaymentMethod;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter
public class PlaceOrderRequest {
    @NotNull(message = "Vui lòng chọn địa chỉ giao hàng")
    private Integer addressId;

    @NotBlank(message = "Tên người nhận không được để trống")
    private String recipientName;

    @NotBlank(message = "Số điện thoại người nhận không được để trống")
    private String recipientPhone;

    @NotNull(message = "Vui lòng chọn phương thức thanh toán")
    private PaymentMethod paymentMethod;
}
