package com.chocolateshop.service.impl;

import com.chocolateshop.dto.response.InventoryBatchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpiryAlertScheduler {

    private final InventoryServiceImpl inventoryService;

    // Chạy mỗi ngày lúc 8 giờ sáng
    @Scheduled(cron = "0 0 8 * * *")
    public void alertExpiringSoon() {
        List<InventoryBatchResponse> batches = inventoryService.getExpiringSoonBatches();
        if (!batches.isEmpty()) {
            log.warn("===== CẢNH BÁO: {} lô hàng sắp hết hạn trong 30 ngày =====", batches.size());
            for (InventoryBatchResponse b : batches) {
                log.warn("Lô: {} | Sản phẩm: {} | HSD: {} | Tồn: {}",
                        b.getBatchCode(), b.getProductName(), b.getExpiryDate(), b.getCurrentQuantity());
            }
        }
    }
}
