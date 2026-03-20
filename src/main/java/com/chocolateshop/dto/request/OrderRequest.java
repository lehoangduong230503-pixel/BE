package com.chocolateshop.dto.request;

import com.chocolateshop.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRequest {

    @NotNull(message = "Địa chỉ giao hàng là bắt buộc")
    private Integer addressId;

    @NotNull(message = "Phương thức thanh toán là bắt buộc")
    private PaymentMethod paymentMethod;

    // Tên người nhận (có thể khác user)
    private String recipientName;
    private String recipientPhone;
}
