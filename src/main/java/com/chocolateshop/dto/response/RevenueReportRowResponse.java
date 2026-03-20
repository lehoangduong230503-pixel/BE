package com.chocolateshop.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RevenueReportRowResponse {
    private LocalDate date;
    private BigDecimal revenue;      // Doanh thu = tổng tiền - hoàn tiền
    private BigDecimal totalVat;
    private BigDecimal codDebt;      // Nợ COD chưa nhận
}
