package com.chocolateshop.service;

import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.chocolateshop.dto.request.PlaceOrderRequest;
import com.chocolateshop.dto.response.OrderResponse;
import com.chocolateshop.dto.response.PageResponse;

public interface OrderService {
    // Customer
    OrderResponse placeOrder(PlaceOrderRequest request);
    OrderResponse getOrderByCode(String orderCode);
    PageResponse<OrderResponse> getMyOrders(String status, Pageable pageable);
    OrderResponse cancelOrderByCustomer(String orderCode);
    void uploadPaymentEvidence(String orderCode, MultipartFile file);

    // Staff + Admin
    PageResponse<OrderResponse> getAllOrders(String status, Pageable pageable);
    OrderResponse approveOrder(String orderCode);
    OrderResponse cancelOrder(String orderCode);
    OrderResponse updateOrderStatus(String orderCode, String newStatus);
    void markCodReceived(String orderCode);
    void confirmCKPayment(String orderCode);
}
