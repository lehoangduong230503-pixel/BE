package com.chocolateshop.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.chocolateshop.dto.request.ReturnRefundRequest;
import com.chocolateshop.dto.response.ApiResponse;
import com.chocolateshop.dto.response.ReturnRefundResponse;
import com.chocolateshop.service.ReturnRefundService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReturnRefundController {

    private final ReturnRefundService returnRefundService;

    // ── ADMIN / STAFF ─────────────────────────────────────────────────────────

    // Admin tạo hoàn hàng cho đơn (FE gọi POST /api/admin/returns)
    @PostMapping("/admin/returns")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<ReturnRefundResponse>> createRequest(
            @Valid @RequestBody ReturnRefundRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Tạo yêu cầu hoàn hàng thành công",
                returnRefundService.createReturnRequest(request)));
    }

    // Lấy hoàn hàng theo orderCode (FE admin gọi GET /api/admin/returns/order/{orderCode})
    @GetMapping("/admin/returns/order/{orderCode}")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<ReturnRefundResponse>> getByOrderAdmin(
            @PathVariable String orderCode) {
        return ResponseEntity.ok(ApiResponse.success(
                returnRefundService.getByOrderCode(orderCode)));
    }

    @GetMapping("/admin/returns")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<List<ReturnRefundResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(returnRefundService.getAllReturnRequests()));
    }

    @PostMapping("/admin/returns/{id}/proof")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<ReturnRefundResponse>> uploadProof(
            @PathVariable Integer id, @RequestParam MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.success(
                "Tải minh chứng hoàn tiền thành công",
                returnRefundService.uploadRefundProof(id, file)));
    }

    @PatchMapping("/admin/returns/{id}/complete")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<ReturnRefundResponse>> complete(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.success(
                "Đã hoàn tiền thành công",
                returnRefundService.markRefundCompleted(id)));
    }

        // Trong ReturnRefundController.java — thêm endpoint này:
    @PatchMapping("/admin/returns/{id}/processing")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<ReturnRefundResponse>> markProcessing(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.success(
            "Đã chuyển sang đang xử lý",
            returnRefundService.markRefundProcessing(id)));
    }

    // ── CUSTOMER ──────────────────────────────────────────────────────────────

    // Khách xem trạng thái hoàn tiền của đơn mình
    @GetMapping("/returns/order/{orderCode}")
    public ResponseEntity<ApiResponse<ReturnRefundResponse>> getByOrder(
            @PathVariable String orderCode) {
        return ResponseEntity.ok(ApiResponse.success(
                returnRefundService.getByOrderCode(orderCode)));
    }
}