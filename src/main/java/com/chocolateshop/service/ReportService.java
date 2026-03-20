package com.chocolateshop.service;

import com.chocolateshop.dto.response.*;
import org.springframework.http.ResponseEntity;
import java.time.LocalDate;
import java.util.List;

public interface ReportService {
    // Báo cáo số lượng theo ngày
    List<DailyOrderCountResponse> getDailyOrderCount(LocalDate date);
    List<ProductSoldCountResponse> getProductSoldCount(LocalDate date);

    // Báo cáo tồn kho tháng
    List<InventoryBatchResponse> getInventoryReport(int month, int year);

    // Báo cáo doanh thu tháng
    RevenueReportResponse getRevenueReport(int month, int year);

    // Xuất Excel
    ResponseEntity<byte[]> exportRevenueReportExcel(int month, int year);
    ResponseEntity<byte[]> exportOrderCountReportExcel(LocalDate date);
    ResponseEntity<byte[]> exportInventoryReportExcel(int month, int year);
}
