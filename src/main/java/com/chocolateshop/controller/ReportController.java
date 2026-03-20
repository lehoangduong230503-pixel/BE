package com.chocolateshop.controller;

import com.chocolateshop.dto.response.*;
import com.chocolateshop.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/order-count")
    public ResponseEntity<ApiResponse<List<DailyOrderCountResponse>>> getOrderCount(@RequestParam String date) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getDailyOrderCount(LocalDate.parse(date))));
    }

    @GetMapping("/product-sold")
    public ResponseEntity<ApiResponse<List<ProductSoldCountResponse>>> getProductSold(@RequestParam String date) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getProductSoldCount(LocalDate.parse(date))));
    }

    @GetMapping("/inventory")
    public ResponseEntity<ApiResponse<List<InventoryBatchResponse>>> getInventory(@RequestParam int month, @RequestParam int year) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getInventoryReport(month, year)));
    }

    @GetMapping("/revenue")
    public ResponseEntity<ApiResponse<RevenueReportResponse>> getRevenue(@RequestParam int month, @RequestParam int year) {
        return ResponseEntity.ok(ApiResponse.success(reportService.getRevenueReport(month, year)));
    }

    @GetMapping("/revenue/export")
    public ResponseEntity<byte[]> exportRevenue(@RequestParam int month, @RequestParam int year) {
        return reportService.exportRevenueReportExcel(month, year);
    }

    @GetMapping("/order-count/export")
    public ResponseEntity<byte[]> exportOrderCount(@RequestParam String date) {
        return reportService.exportOrderCountReportExcel(LocalDate.parse(date));
    }

    @GetMapping("/inventory/export")
    public ResponseEntity<byte[]> exportInventory(@RequestParam int month, @RequestParam int year) {
        return reportService.exportInventoryReportExcel(month, year);
    }
}
