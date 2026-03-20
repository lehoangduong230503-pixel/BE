package com.chocolateshop.controller;

import org.springframework.data.domain.PageRequest;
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

import com.chocolateshop.dto.request.PlaceOrderRequest;
import com.chocolateshop.dto.response.ApiResponse;
import com.chocolateshop.dto.response.OrderResponse;
import com.chocolateshop.dto.response.PageResponse;
import com.chocolateshop.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // Khách đặt hàng (chỉ CUSTOMER)
    @PostMapping("/orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Đặt hàng thành công", orderService.placeOrder(request)));
    }

    // Khách xem đơn của mình (có filter status)
    @GetMapping("/orders/my")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size,
            @RequestParam(required = false) String status) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getMyOrders(status, PageRequest.of(page, size))));
    }

    @GetMapping("/orders/{orderCode}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(@PathVariable String orderCode) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrderByCode(orderCode)));
    }

    @PatchMapping("/orders/{orderCode}/cancel")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelMyOrder(@PathVariable String orderCode) {
        return ResponseEntity.ok(ApiResponse.success("Hủy đơn thành công", orderService.cancelOrderByCustomer(orderCode)));
    }
    
    // Khách tải minh chứng chuyển khoản
    @PostMapping("/orders/{orderCode}/payment-evidence")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ApiResponse<Void>> uploadEvidence(@PathVariable String orderCode, @RequestParam MultipartFile file) {
        orderService.uploadPaymentEvidence(orderCode, file);
        return ResponseEntity.ok(ApiResponse.success("Tải minh chứng thành công", null));
    }

    // Staff + Admin: quản lý đơn hàng
    @GetMapping("/admin/orders")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<OrderResponse>>> getAllOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getAllOrders(status, PageRequest.of(page, size))));
    }

    @PatchMapping("/admin/orders/{orderCode}/approve")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> approveOrder(@PathVariable String orderCode) {
        return ResponseEntity.ok(ApiResponse.success("Duyệt đơn thành công", orderService.approveOrder(orderCode)));
    }

    @PatchMapping("/admin/orders/{orderCode}/cancel")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(@PathVariable String orderCode) {
        return ResponseEntity.ok(ApiResponse.success("Hủy đơn thành công", orderService.cancelOrder(orderCode)));
    }

    @PatchMapping("/admin/orders/{orderCode}/status")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(@PathVariable String orderCode, @RequestParam String newStatus) {
        return ResponseEntity.ok(ApiResponse.success("Cập nhật trạng thái thành công", orderService.updateOrderStatus(orderCode, newStatus)));
    }

    @PatchMapping("/admin/orders/{orderCode}/cod-received")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> markCodReceived(@PathVariable String orderCode) {
        orderService.markCodReceived(orderCode);
        return ResponseEntity.ok(ApiResponse.success("Đã xác nhận nhận tiền COD", null));
    }

    @PatchMapping("/admin/orders/{orderCode}/confirm-payment")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> confirmPayment(@PathVariable String orderCode) {
        orderService.confirmCKPayment(orderCode);
        return ResponseEntity.ok(ApiResponse.success("Đã xác nhận thanh toán chuyển khoản", null));
    }
}
