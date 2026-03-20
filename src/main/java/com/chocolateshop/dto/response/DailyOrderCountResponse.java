package com.chocolateshop.dto.response;

import lombok.*;
import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DailyOrderCountResponse {
    private LocalDate date;
    private Long orderCount;
}
