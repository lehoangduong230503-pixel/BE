package com.chocolateshop.service.impl;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.chocolateshop.dto.request.ReturnRefundRequest;
import com.chocolateshop.dto.response.ReturnRefundResponse;
import com.chocolateshop.entity.Order;
import com.chocolateshop.entity.ReturnRefund;
import com.chocolateshop.entity.User;
import com.chocolateshop.enums.PaymentStatus;
import com.chocolateshop.enums.RefundStatus;
import com.chocolateshop.exception.AppException;
import com.chocolateshop.exception.ResourceNotFoundException;
import com.chocolateshop.repository.OrderRepository;
import com.chocolateshop.repository.PaymentRepository;
import com.chocolateshop.repository.ReturnRefundRepository;
import com.chocolateshop.service.ReturnRefundService;
import com.chocolateshop.util.SecurityUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReturnRefundServiceImpl implements ReturnRefundService {

    private final ReturnRefundRepository returnRefundRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final SecurityUtils securityUtils;

    @Override
    @Transactional
    public ReturnRefundResponse createReturnRequest(ReturnRefundRequest request) {
        Order order = orderRepository.findByOrderCode(request.getOrderCode())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));

        User currentUser = securityUtils.getCurrentUser();

        // 1. VƯỢT RÀO CẢN QUYỀN: Lấy chuỗi từ Enum RoleName
        boolean isAdminOrStaff = false;
        if (currentUser.getRole() != null && currentUser.getRole().getRoleName() != null) {
            // Lấy tên của Enum thành String (VD: "ADMIN", "STAFF")
            String roleStr = currentUser.getRole().getRoleName().name(); 
            isAdminOrStaff = roleStr.equals("ADMIN") || roleStr.equals("STAFF");
        }

        // Nếu KHÔNG phải Admin/Staff thì mới ép buộc kiểm tra ID người dùng
        if (!isAdminOrStaff && !order.getUser().getId().equals(currentUser.getId())) {
            throw new AppException("Không có quyền tạo yêu cầu hoàn tiền cho đơn hàng này");
        }

        // 2. VƯỢT RÀO CẢN TRẠNG THÁI: Cho phép hoàn tiền đơn ĐÃ_GIAO hoặc ĐÃ_HỦY
        boolean isDaGiao = order.getOrderStatus() == com.chocolateshop.enums.OrderStatus.DA_GIAO;
        boolean isDaHuy  = order.getOrderStatus() == com.chocolateshop.enums.OrderStatus.DA_HUY;

        if (!isDaGiao && !isDaHuy) {
            throw new AppException("Chỉ có thể yêu cầu hoàn tiền cho đơn hàng đã giao hoặc đơn đã hủy");
        }

        // Không cho tạo yêu cầu trùng lặp
        if (returnRefundRepository.findByOrderId(order.getId()).isPresent()) {
            throw new AppException("Đơn hàng này đã có yêu cầu hoàn tiền");
        }

        // Nếu FE không gửi refundAmount, tự lấy totalAmount của đơn
        BigDecimal refundAmount = request.getRefundAmount() != null
                ? request.getRefundAmount()
                : order.getTotalAmount();

        ReturnRefund returnRefund = ReturnRefund.builder()
                .order(order)
                .reason(request.getReason())
                .refundAmount(refundAmount)
                .refundStatus(RefundStatus.CHO_XU_LY)
                .build();
        return toResponse(returnRefundRepository.save(returnRefund));
    }

    @Override
    public ReturnRefundResponse getByOrderCode(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng"));
        ReturnRefund rr = returnRefundRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không có yêu cầu hoàn tiền cho đơn này"));
        return toResponse(rr);
    }

    @Override
    public List<ReturnRefundResponse> getAllReturnRequests() {
        return returnRefundRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ReturnRefundResponse uploadRefundProof(Integer refundId, MultipartFile file) {
        ReturnRefund rr = returnRefundRepository.findById(refundId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu hoàn tiền"));
        String filename = saveFile(file, "refund-proof");
        rr.setRefundProofImg(filename);
        rr.setRefundStatus(RefundStatus.DANG_XU_LY);
        User staff = securityUtils.getCurrentUser();
        rr.setHandledBy(staff);
        return toResponse(returnRefundRepository.save(rr));
    }

    @Override
    @Transactional
    public ReturnRefundResponse markRefundCompleted(Integer refundId) {
        ReturnRefund rr = returnRefundRepository.findById(refundId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu hoàn tiền"));
        rr.setRefundStatus(RefundStatus.DA_HOAN_TIEN);
        rr.setCompletedAt(LocalDateTime.now());
        returnRefundRepository.save(rr);

        paymentRepository.findByOrderId(rr.getOrder().getId()).ifPresent(p -> {
            p.setPaymentStatus(PaymentStatus.DA_HOAN_TIEN);
            paymentRepository.save(p);
        });

        return toResponse(rr);
    }

        // Trong ReturnRefundServiceImpl.java — thêm method:
    @Override
    @Transactional
    public ReturnRefundResponse markRefundProcessing(Integer refundId) {
        ReturnRefund rr = returnRefundRepository.findById(refundId)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu hoàn tiền"));
        rr.setRefundStatus(RefundStatus.DANG_XU_LY);
        return toResponse(returnRefundRepository.save(rr));
    }

    private String saveFile(MultipartFile file, String subfolder) {
        try {
            String uploadDir = "uploads/" + subfolder + "/";
            Files.createDirectories(Paths.get(uploadDir));
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Files.copy(file.getInputStream(), Paths.get(uploadDir + filename),
                    StandardCopyOption.REPLACE_EXISTING);
            return uploadDir + filename;
        } catch (IOException e) {
            throw new AppException("Không thể lưu file: " + e.getMessage());
        }
    }

private ReturnRefundResponse toResponse(ReturnRefund rr) {
    RefundStatus rs = rr.getRefundStatus();
    return ReturnRefundResponse.builder()
            .id(rr.getId())
            .orderCode(rr.getOrder().getOrderCode())
            .reason(rr.getReason())
            .refundAmount(rr.getRefundAmount())
            .evidenceImage(rr.getEvidenceImage())
            .refundProofImg(rr.getRefundProofImg())
            .refundStatus(rs != null ? rs.getDisplayName() : null)
            .refundStatusRaw(rs != null ? rs.name() : null)
            .handledByName(rr.getHandledBy() != null ? rr.getHandledBy().getFullName() : null)
            .createdAt(rr.getCreatedAt())
            .completedAt(rr.getCompletedAt())
            .build();
}
}