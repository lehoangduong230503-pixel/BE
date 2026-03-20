package com.chocolateshop.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RevenueReportResponse {
    private int month;
    private int year;
    private List<RevenueReportRowResponse> rows;
    private BigDecimal totalRevenue;
    private BigDecimal totalVat;
    private BigDecimal totalCodDebt;
}
