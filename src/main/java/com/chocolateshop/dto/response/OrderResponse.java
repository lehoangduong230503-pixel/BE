package com.chocolateshop.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderResponse {
    private Integer id;
    private String orderCode;
    private String recipientName;
    private String recipientPhone;
    private String shippingAddressSnapshot;
    private BigDecimal subtotal;
    private BigDecimal vatAmount;
    private BigDecimal shippingFee;
    private BigDecimal totalAmount;
    private String orderStatus;          // display name: "Chờ xử lý"
    private String orderStatusRaw;       // enum name: "CHO_XU_LY"
    private String paymentMethod;        // display name: "COD"
    private String paymentMethodRaw;     // enum name: "COD" / "CHUYEN_KHOAN"
    private String paymentStatus;        // display name: "Đã thanh toán"
    private String paymentStatusRaw;     // enum name: "DA_THANH_TOAN"
    private Boolean codReceived;
    private String evidenceImage;        // ảnh CK của khách
    private String refundStatus;         // display name trạng thái hoàn
    private String refundStatusRaw;      // enum name: "DA_HOAN_TIEN"
    private LocalDateTime createdAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime shippedAt;
    private LocalDateTime completedAt;
    private List<OrderItemResponse> items;
}
