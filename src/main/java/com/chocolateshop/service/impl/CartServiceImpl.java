package com.chocolateshop.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chocolateshop.dto.request.CartItemRequest;
import com.chocolateshop.dto.response.CartItemResponse;
import com.chocolateshop.dto.response.CartResponse;
import com.chocolateshop.entity.Cart;
import com.chocolateshop.entity.CartItem;
import com.chocolateshop.entity.Product;
import com.chocolateshop.entity.User;
import com.chocolateshop.exception.AppException;
import com.chocolateshop.exception.ResourceNotFoundException;
import com.chocolateshop.repository.CartItemRepository;
import com.chocolateshop.repository.CartRepository;
import com.chocolateshop.repository.ProductRepository;
import com.chocolateshop.service.CartService;
import com.chocolateshop.util.SecurityUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final SecurityUtils securityUtils;

    @Override
    public CartResponse getCart() {
        User user = securityUtils.getCurrentUser();
        Cart cart = getOrCreateCart(user);
        return toCartResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse addItem(CartItemRequest request) {
        User user = securityUtils.getCurrentUser();
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));

        if (!product.getIsActive()) throw new AppException("Sản phẩm hiện không còn bán");

        Cart cart = getOrCreateCart(user);
        Optional<CartItem> existing = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId());

        if (existing.isPresent()) {
            CartItem item = existing.get();
            int newQuantity = item.getQuantity() + request.getQuantity();

            // 👉 SỬA LỖI: Kiểm tra (Số đang có + Số vừa thêm) so với Tồn kho
            if (product.getTotalStock() < newQuantity) {
                throw new AppException("Chỉ còn tối đa ${maxStock} sản phẩm!");
            }

            item.setQuantity(newQuantity);
            cartItemRepository.save(item);
        } else {
            // Nếu chưa có trong giỏ thì mới kiểm tra kiểu cũ
            if (product.getTotalStock() < request.getQuantity()) {
                throw new AppException("Đã đạt số lượng tồn kho tối đa!");
            }
            
            CartItem newItem = CartItem.builder()
                    .cart(cart).product(product).quantity(request.getQuantity()).build();
            cartItemRepository.save(newItem);
        }
        
        return toCartResponse(cartRepository.findById(cart.getId()).orElse(cart));
    }

    @Override
    @Transactional
    public CartResponse updateItem(Integer cartItemId, Integer quantity) {
        User user = securityUtils.getCurrentUser();
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm trong giỏ"));
        if (!item.getCart().getUser().getId().equals(user.getId())) {
            throw new AppException("Không có quyền thay đổi giỏ hàng này");
        }
        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }
        Cart cart = cartRepository.findByUserId(user.getId()).orElseThrow();
        return toCartResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse removeItem(Integer cartItemId) {
        User user = securityUtils.getCurrentUser();
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm trong giỏ"));
        if (!item.getCart().getUser().getId().equals(user.getId())) {
            throw new AppException("Không có quyền xóa sản phẩm này");
        }
        cartItemRepository.delete(item);
        Cart cart = cartRepository.findByUserId(user.getId()).orElseThrow();
        return toCartResponse(cart);
    }

    @Override
    @Transactional
    public void clearCart() {
        User user = securityUtils.getCurrentUser();
        cartRepository.findByUserId(user.getId()).ifPresent(cart -> {
            cart.getCartItems().clear();
            cartRepository.save(cart);
        });
    }

    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUserId(user.getId()).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(user);
            cart.setCartItems(new ArrayList<>());
            return cartRepository.save(cart);
        });
    }

    private CartResponse toCartResponse(Cart cart) {
        List<CartItemResponse> items = cartItemRepository.findByCartId(cart.getId()).stream()
                .map(item -> CartItemResponse.builder()
                        .cartItemId(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .productImage(item.getProduct().getMainImage())
                        .unitPrice(item.getProduct().getPrice())
                        .quantity(item.getQuantity())
                        .subtotal(item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                        .totalStock(item.getProduct().getTotalStock())
                        
                        .build())
                .collect(Collectors.toList());

        BigDecimal total = items.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartResponse.builder().cartId(cart.getId()).items(items).totalPrice(total).build();
    }
}