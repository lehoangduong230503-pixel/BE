package com.chocolateshop.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chocolateshop.dto.request.InventoryBatchRequest;
import com.chocolateshop.dto.response.ApiResponse;
import com.chocolateshop.dto.response.InventoryBatchResponse;
import com.chocolateshop.service.InventoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/batches")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<InventoryBatchResponse>> createBatch(@Valid @RequestBody InventoryBatchRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Nhập kho thành công", inventoryService.createBatch(request)));
    }

    @GetMapping("/batches")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<List<InventoryBatchResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.getAllBatches()));
    }

    @GetMapping("/batches/product/{productId}")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<List<InventoryBatchResponse>>> getByProduct(@PathVariable Integer productId) {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.getBatchesByProduct(productId)));
    }

    @GetMapping("/batches/expiring-soon")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<List<InventoryBatchResponse>>> getExpiringSoon() {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.getExpiringSoonBatches()));
    }

    @PatchMapping("/batches/{batchId}/discard")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> discardBatch(@PathVariable Integer batchId) {
        inventoryService.discardBatch(batchId);
        return ResponseEntity.ok(ApiResponse.success("Đã hủy lô hàng thành công", null));
    }
}
