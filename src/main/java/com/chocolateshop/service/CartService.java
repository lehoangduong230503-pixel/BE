package com.chocolateshop.service;

import com.chocolateshop.dto.request.CartItemRequest;
import com.chocolateshop.dto.response.CartResponse;

public interface CartService {
    CartResponse getCart();
    CartResponse addItem(CartItemRequest request);
    CartResponse updateItem(Integer cartItemId, Integer quantity);
    CartResponse removeItem(Integer cartItemId);
    void clearCart();
}
