package com.chocolateshop.service.impl;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.chocolateshop.dto.request.PlaceOrderRequest;
import com.chocolateshop.dto.response.OrderItemResponse;
import com.chocolateshop.dto.response.OrderResponse;
import com.chocolateshop.dto.response.PageResponse;
import com.chocolateshop.entity.Address;
import com.chocolateshop.entity.Cart;
import com.chocolateshop.entity.CartItem;
import com.chocolateshop.entity.InventoryBatch;
import com.chocolateshop.entity.Order;
import com.chocolateshop.entity.OrderItem;
import com.chocolateshop.entity.OrderLog;
import com.chocolateshop.entity.Payment;
import com.chocolateshop.entity.Product;
import com.chocolateshop.entity.ReturnRefund;
import com.chocolateshop.entity.User;
import com.chocolateshop.enums.BatchStatus;
import com.chocolateshop.enums.OrderStatus;
import com.chocolateshop.enums.PaymentMethod;
import com.chocolateshop.enums.PaymentStatus;
import com.chocolateshop.enums.RoleName;
import com.chocolateshop.exception.AppException;
import com.chocolateshop.exception.ResourceNotFoundException;
import com.chocolateshop.repository.AddressRepository;
import com.chocolateshop.repository.CartItemRepository;
import com.chocolateshop.repository.CartRepository;
import com.chocolateshop.repository.InventoryBatchRepository;
import com.chocolateshop.repository.OrderItemRepository;
import com.chocolateshop.repository.OrderLogRepository;
import com.chocolateshop.repository.OrderRepository;
import com.chocolateshop.repository.PaymentRepository;
import com.chocolateshop.repository.ProductRepository;
import com.chocolateshop.repository.ReturnRefundRepository;
import com.chocolateshop.service.OrderService;
import com.chocolateshop.util.OrderCodeGenerator;
import com.chocolateshop.util.SecurityUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderLogRepository orderLogRepository;
    private final PaymentRepository paymentRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final AddressRepository addressRepository;
    private final InventoryBatchRepository batchRepository;
    private final ProductRepository productRepository;
    private final ReturnRefundRepository returnRefundRepository;
    private final SecurityUtils securityUtils;
    private final OrderCodeGenerator orderCodeGenerator;

    private static final BigDecimal VAT_RATE = new BigDecimal("0.08");

    @Override
    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        User user = securityUtils.getCurrentUser();
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new AppException("Giỏ hàng trống"));

        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        if (cartItems.isEmpty()) throw new AppException("Giỏ hàng trống");

        Address address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy địa chỉ giao hàng"));
        if (!address.getUser().getId().equals(user.getId())) {
            throw new AppException("Địa chỉ giao hàng không hợp lệ");
        }

        // Tính tiền
        BigDecimal subtotal = cartItems.stream()
                .map(ci -> ci.getProduct().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal vatAmount = subtotal.multiply(VAT_RATE);
        BigDecimal shippingFee = address.getShippingZone().getFee();
        BigDecimal totalAmount = subtotal.add(vatAmount).add(shippingFee);

        // Snapshot địa chỉ
        String addressSnapshot = address.getShippingZone().getCityName() + " - " + address.getAddressDetail();

        Order order = Order.builder()
                .orderCode(orderCodeGenerator.generate())
                .user(user)
                .recipientName(request.getRecipientName())
                .recipientPhone(request.getRecipientPhone())
                .shippingAddressSnapshot(addressSnapshot)
                .subtotal(subtotal)
                .vatRate(VAT_RATE)
                .vatAmount(vatAmount)
                .shippingFee(shippingFee)
                .totalAmount(totalAmount)
                .orderStatus(OrderStatus.CHO_XU_LY)
                .build();
        orderRepository.save(order);

        // Tạo order items & trừ kho FEFO
        for (CartItem ci : cartItems) {
            // Kiểm tra sản phẩm còn active không
            if (!ci.getProduct().getIsActive()) {
                throw new AppException("Sản phẩm \"" + ci.getProduct().getName() + "\" hiện không còn bán. Vui lòng xóa khỏi giỏ hàng.");
            }
            int remaining = ci.getQuantity();
            List<InventoryBatch> batches = batchRepository.findAvailableBatchesByProductIdFEFO(ci.getProduct().getId());

            for (InventoryBatch batch : batches) {
                if (remaining <= 0) break;
                int take = Math.min(batch.getCurrentQuantity(), remaining);

                OrderItem item = OrderItem.builder()
                        .order(order).product(ci.getProduct()).batch(batch)
                        .quantity(take)
                        .priceAtPurchase(ci.getProduct().getPrice())
                        .build();
                orderItemRepository.save(item);

                batch.setCurrentQuantity(batch.getCurrentQuantity() - take);
                if (batch.getCurrentQuantity() == 0) batch.setStatus(BatchStatus.HET_HANG);
                batchRepository.save(batch);

                remaining -= take;
            }
            if (remaining > 0) throw new AppException("Không đủ hàng cho sản phẩm: " + ci.getProduct().getName());

            // Cập nhật sold_count và recalculate total_stock từ các lô
            Product product = ci.getProduct();
            product.setSoldCount(product.getSoldCount() + ci.getQuantity());
            recalculateTotalStock(product);
            productRepository.save(product);
        }

        // Tạo payment
        Payment payment = Payment.builder()
                .order(order)
                .paymentMethod(request.getPaymentMethod())
                .amount(totalAmount)
                .paymentStatus(PaymentStatus.CHO_XU_LY)
                .codReceived(false)
                .build();
        paymentRepository.save(payment);

        // Log
        logOrderStatus(order, null, OrderStatus.CHO_XU_LY.name(), user);

        // Xóa giỏ hàng
        cart.getCartItems().clear();
        cartRepository.save(cart);

        return toOrderResponse(order);
    }

    @Override
    public OrderResponse getOrderByCode(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + orderCode));
        User currentUser = securityUtils.getCurrentUser();
        // Khách chỉ xem được đơn của mình
        RoleName role = currentUser.getRole().getRoleName();
        if (role == RoleName.CUSTOMER && !order.getUser().getId().equals(currentUser.getId())) {
            throw new AppException("Không có quyền xem đơn hàng này");
        }
        return toOrderResponse(order);
    }

    @Override
    public PageResponse<OrderResponse> getMyOrders(String status, Pageable pageable) {
        User user = securityUtils.getCurrentUser();
        Page<Order> page;
        if (status != null && !status.isBlank()) {
            try {
                OrderStatus orderStatus = OrderStatus.valueOf(status);
                page = orderRepository.findByUserIdAndOrderStatus(user.getId(), orderStatus, pageable);
            } catch (IllegalArgumentException e) {
                page = orderRepository.findByUserId(user.getId(), pageable);
            }
        } else {
            page = orderRepository.findByUserId(user.getId(), pageable);
        }
        return toPageResponse(page);
    }

    @Override
    @Transactional
    public void uploadPaymentEvidence(String orderCode, MultipartFile file) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
        User user = securityUtils.getCurrentUser();
        if (!order.getUser().getId().equals(user.getId())) throw new AppException("Không có quyền");

        String filename = saveFile(file, "payment-evidence");
        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thanh toán"));
        if (payment.getPaymentMethod() != PaymentMethod.CHUYEN_KHOAN) {
            throw new AppException("Chỉ đơn chuyển khoản mới cần upload minh chứng");
        }
        payment.setEvidenceImage(filename);
        // Chuyển sang trạng thái chờ xác nhận để admin/staff review
        payment.setPaymentStatus(PaymentStatus.CHO_XAC_NHAN);
        paymentRepository.save(payment);
    }

    @Override
    public PageResponse<OrderResponse> getAllOrders(String status, Pageable pageable) {
        Page<Order> page;
        if (status != null && !status.isBlank()) {
            OrderStatus orderStatus = OrderStatus.valueOf(status);
            page = orderRepository.findByOrderStatus(orderStatus, pageable);
        } else {
            page = orderRepository.findAll(pageable);
        }
        return toPageResponse(page);
    }

    @Override
    @Transactional
    public OrderResponse approveOrder(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
        if (order.getOrderStatus() != OrderStatus.CHO_XU_LY) {
            throw new AppException("Chỉ có thể duyệt đơn đang ở trạng thái Chờ xử lý");
        }
        User staff = securityUtils.getCurrentUser();
        String prevStatus = order.getOrderStatus().name();
        order.setOrderStatus(OrderStatus.DANG_DONG_GOI);
        order.setConfirmedAt(LocalDateTime.now());
        orderRepository.save(order);
        logOrderStatus(order, prevStatus, OrderStatus.DANG_DONG_GOI.name(), staff);
        return toOrderResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
        if (order.getOrderStatus() != OrderStatus.CHO_XU_LY) {
            throw new AppException("Chỉ có thể hủy đơn đang ở trạng thái Chờ xử lý");
        }
        User staff = securityUtils.getCurrentUser();
        String prevStatus = order.getOrderStatus().name();
        order.setOrderStatus(OrderStatus.DA_HUY);
        orderRepository.save(order);

        // Hoàn lại tồn kho
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        for (OrderItem item : items) {
            InventoryBatch batch = item.getBatch();
            batch.setCurrentQuantity(batch.getCurrentQuantity() + item.getQuantity());
            if (batch.getStatus() == BatchStatus.HET_HANG) batch.setStatus(BatchStatus.DANG_DUNG);
            batchRepository.save(batch);

            Product product = item.getProduct();
            product.setSoldCount(Math.max(0, product.getSoldCount() - item.getQuantity()));
            recalculateTotalStock(product);
            productRepository.save(product);
        }
        logOrderStatus(order, prevStatus, OrderStatus.DA_HUY.name(), staff);
        return toOrderResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(String orderCode, String newStatus) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
        User staff = securityUtils.getCurrentUser();
        String prevStatus = order.getOrderStatus().name();
        OrderStatus status = OrderStatus.valueOf(newStatus);
        order.setOrderStatus(status);

        if (status == OrderStatus.DANG_GIAO) order.setShippedAt(LocalDateTime.now());
        if (status == OrderStatus.DA_GIAO) order.setCompletedAt(LocalDateTime.now());

        orderRepository.save(order);
        logOrderStatus(order, prevStatus, newStatus, staff);
        return toOrderResponse(order);
    }

    @Override
    @Transactional
    public void markCodReceived(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thanh toán"));
        if (payment.getPaymentMethod() != PaymentMethod.COD) {
            throw new AppException("Chức năng này chỉ dành cho đơn COD");
        }
        payment.setCodReceived(true);
        payment.setCodReceivedAt(LocalDateTime.now());
        payment.setPaymentStatus(PaymentStatus.DA_THANH_TOAN);
        paymentRepository.save(payment);
    }

    @Override
    @Transactional
    public void confirmCKPayment(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thanh toán"));
        if (payment.getPaymentMethod() != PaymentMethod.CHUYEN_KHOAN) {
            throw new AppException("Chức năng này chỉ dành cho đơn chuyển khoản");
        }
        if (payment.getEvidenceImage() == null || payment.getEvidenceImage().isBlank()) {
            throw new AppException("Khách hàng chưa upload minh chứng chuyển khoản");
        }
        payment.setPaymentStatus(PaymentStatus.DA_THANH_TOAN);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);
        // Tự động duyệt đơn nếu đang CHO_XU_LY
        if (order.getOrderStatus() == OrderStatus.CHO_XU_LY) {
            order.setOrderStatus(OrderStatus.DANG_DONG_GOI);
            order.setConfirmedAt(LocalDateTime.now());
            orderRepository.save(order);
            logOrderStatus(order, OrderStatus.CHO_XU_LY.name(), OrderStatus.DANG_DONG_GOI.name(), securityUtils.getCurrentUser());
        }
    }

    @Override
    @Transactional
    public OrderResponse cancelOrderByCustomer(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng: " + orderCode));

        User currentUser = securityUtils.getCurrentUser();
        // Kiểm tra đơn hàng thuộc về khách hàng này
        if (!order.getUser().getId().equals(currentUser.getId())) {
            throw new AppException("Không có quyền hủy đơn hàng này");
        }
        if (order.getOrderStatus() != OrderStatus.CHO_XU_LY) {
            throw new AppException("Chỉ có thể hủy đơn đang ở trạng thái Chờ xử lý");
        }

        String prevStatus = order.getOrderStatus().name();
        order.setOrderStatus(OrderStatus.DA_HUY);
        orderRepository.save(order);

        // Hoàn lại tồn kho
        List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
        for (OrderItem item : items) {
            InventoryBatch batch = item.getBatch();
            batch.setCurrentQuantity(batch.getCurrentQuantity() + item.getQuantity());
            if (batch.getStatus() == BatchStatus.HET_HANG) batch.setStatus(BatchStatus.DANG_DUNG);
            batchRepository.save(batch);

            Product product = item.getProduct();
            product.setSoldCount(Math.max(0, product.getSoldCount() - item.getQuantity()));
            recalculateTotalStock(product);
            productRepository.save(product);
        }
        logOrderStatus(order, prevStatus, OrderStatus.DA_HUY.name(), currentUser);
        return toOrderResponse(order);
    }

    // Tính lại tổng kho từ các lô DANG_DUNG còn hàng
    private void recalculateTotalStock(Product product) {
        int total = batchRepository.findByProductId(product.getId()).stream()
                .filter(b -> b.getStatus() == com.chocolateshop.enums.BatchStatus.DANG_DUNG
                          && b.getCurrentQuantity() > 0)
                .mapToInt(com.chocolateshop.entity.InventoryBatch::getCurrentQuantity)
                .sum();
        product.setTotalStock(total);
    }

    private void logOrderStatus(Order order, String from, String to, User updatedBy) {
        OrderLog log = OrderLog.builder()
                .order(order).fromStatus(from).toStatus(to).updatedBy(updatedBy).build();
        orderLogRepository.save(log);
    }

    private String saveFile(MultipartFile file, String subfolder) {
        try {
            String uploadDir = "uploads/" + subfolder + "/";
            Files.createDirectories(Paths.get(uploadDir));
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Files.copy(file.getInputStream(), Paths.get(uploadDir + filename), StandardCopyOption.REPLACE_EXISTING);
            return uploadDir + filename;
        } catch (IOException e) {
            throw new AppException("Không thể lưu file: " + e.getMessage());
        }
    }

    private OrderResponse toOrderResponse(Order order) {
        Payment payment = paymentRepository.findByOrderId(order.getId()).orElse(null);
        ReturnRefund refund = returnRefundRepository.findByOrderId(order.getId()).orElse(null);

        List<OrderItemResponse> items = orderItemRepository.findByOrderId(order.getId()).stream()
                .map(oi -> OrderItemResponse.builder()
                        .productId(oi.getProduct().getId())
                        .productName(oi.getProduct().getName())
                        .productImage(oi.getProduct().getMainImage())
                        .quantity(oi.getQuantity())
                        .priceAtPurchase(oi.getPriceAtPurchase())
                        .lineTotal(oi.getPriceAtPurchase().multiply(BigDecimal.valueOf(oi.getQuantity())))
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .recipientName(order.getRecipientName())
                .recipientPhone(order.getRecipientPhone())
                .shippingAddressSnapshot(order.getShippingAddressSnapshot())
                .subtotal(order.getSubtotal())
                .vatAmount(order.getVatAmount())
                .shippingFee(order.getShippingFee())
                .totalAmount(order.getTotalAmount())
                .orderStatus(order.getOrderStatus().getDisplayName())
                .orderStatusRaw(order.getOrderStatus().name())
                .paymentMethod(payment != null ? payment.getPaymentMethod().getDisplayName() : null)
                .paymentMethodRaw(payment != null ? payment.getPaymentMethod().name() : null)
                .paymentStatus(payment != null ? payment.getPaymentStatus().getDisplayName() : null)
                .paymentStatusRaw(payment != null ? payment.getPaymentStatus().name() : null)
                .codReceived(payment != null && Boolean.TRUE.equals(payment.getCodReceived()))
                .evidenceImage(payment != null ? payment.getEvidenceImage() : null)
                .refundStatus(refund != null ? refund.getRefundStatus().getDisplayName() : null)
                .refundStatusRaw(refund != null ? refund.getRefundStatus().name() : null)
                .createdAt(order.getCreatedAt())
                .confirmedAt(order.getConfirmedAt())
                .shippedAt(order.getShippedAt())
                .completedAt(order.getCompletedAt())
                .items(items)
                .build();
    }

    private PageResponse<OrderResponse> toPageResponse(Page<Order> page) {
        return PageResponse.<OrderResponse>builder()
                .content(page.getContent().stream().map(this::toOrderResponse).collect(Collectors.toList()))
                .page(page.getNumber()).size(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages())
                .build();
    }
}