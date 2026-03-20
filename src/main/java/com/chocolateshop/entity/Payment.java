package com.chocolateshop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.chocolateshop.enums.PaymentMethod;
import com.chocolateshop.enums.PaymentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", unique = true, nullable = false)
    private Order order;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 50)
    private PaymentMethod paymentMethod;

    @Column(name = "amount", precision = 18, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 50)
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.CHO_XU_LY;

    @Column(name = "evidence_image", length = 255)
    private String evidenceImage;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    // Đánh dấu nhân viên đã nhận tiền COD từ đơn vị vận chuyển
    @Column(name = "cod_received")
    @Builder.Default
    private Boolean codReceived = false;

    @Column(name = "cod_received_at")
    private LocalDateTime codReceivedAt;
}
