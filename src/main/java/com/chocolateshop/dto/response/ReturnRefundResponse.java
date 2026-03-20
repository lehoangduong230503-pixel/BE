package com.chocolateshop.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReturnRefundResponse {
    private Integer id;
    private String orderCode;
    private String reason;
    private BigDecimal refundAmount;
    private String evidenceImage;
    private String refundProofImg;
    private String refundStatus;
    private String handledByName;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private String refundStatusRaw;
}
