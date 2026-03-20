package com.chocolateshop.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.chocolateshop.dto.request.InventoryBatchRequest;
import com.chocolateshop.dto.response.InventoryBatchResponse;
import com.chocolateshop.entity.InventoryBatch;
import com.chocolateshop.entity.Product;
import com.chocolateshop.enums.BatchStatus;
import com.chocolateshop.exception.AppException;
import com.chocolateshop.exception.ResourceNotFoundException;
import com.chocolateshop.repository.InventoryBatchRepository;
import com.chocolateshop.repository.ProductRepository;
import com.chocolateshop.service.InventoryService;

//import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryBatchRepository batchRepository;
    private final ProductRepository productRepository;

    // ── Nhập kho ─────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public InventoryBatchResponse createBatch(InventoryBatchRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoff = now.plusDays(15);

        // Validate ngày nhập và ngày sản xuất phải là quá khứ hoặc hôm nay
        if (request.getImportDate() != null && request.getImportDate().isAfter(now)) {
            throw new AppException("Ngày nhập kho không hợp lệ!");
        }
        if (request.getManufactureDate() != null && request.getManufactureDate().isAfter(now)) {
            throw new AppException("Ngày sản xuất không hợp lệ!");
        }
        // Ngày hết hạn phải sau ngày sản xuất
        if (request.getManufactureDate() != null && request.getExpiryDate() != null
                && request.getExpiryDate().isBefore(request.getManufactureDate())) {
            throw new AppException("Ngày hết hạn phải sau ngày sản xuất");
        }

        // Nếu lô nhập vào đã <= 15 ngày hết hạn → set HET_HANG, qty = 0 ngay
        boolean isExpiringSoon = request.getExpiryDate().isBefore(cutoff);
        BatchStatus initStatus = isExpiringSoon ? BatchStatus.HET_HANG : BatchStatus.DANG_DUNG;
        int initQty = isExpiringSoon ? 0 : request.getImportQuantity();

        if (isExpiringSoon) {
           throw new AppException("Không thể nhập lô hàng có hạn sử dụng dưới 15 ngày");
        }

        InventoryBatch batch = InventoryBatch.builder()
                .product(product)
                .batchCode(request.getBatchCode())
                .importDate(request.getImportDate())
                .manufactureDate(request.getManufactureDate())
                .expiryDate(request.getExpiryDate())
                .importQuantity(request.getImportQuantity())
                .currentQuantity(initQty)
                .status(initStatus)
                .build();
        batchRepository.save(batch);

        recalculateTotalStock(product);
        productRepository.save(product);
        return toBatchResponse(batch);
    }

    // ── Lấy danh sách lô ─────────────────────────────────────────────────────

    @Override
    public List<InventoryBatchResponse> getAllBatches() {
        return batchRepository.findAll().stream()
                .filter(b -> b.getStatus() != BatchStatus.DA_HUY)
                .map(this::toBatchResponse).collect(Collectors.toList());
    }

    @Override
    public List<InventoryBatchResponse> getBatchesByProduct(Integer productId) {
        return batchRepository.findByProductId(productId).stream()
                .map(this::toBatchResponse).collect(Collectors.toList());
    }

    @Override
    public List<InventoryBatchResponse> getExpiringSoonBatches() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime warningDate = now.plusDays(30);
        // Lấy các lô DANG_DUNG còn hàng và hết hạn trong 30 ngày
        return batchRepository.findBatchesExpiringSoon(now, warningDate).stream()
                // Lọc bỏ các lô đã hủy khỏi danh sách cảnh báo sắp hết hạn
                .filter(b -> b.getStatus() != BatchStatus.DA_HUY)
                .map(b -> {
                    InventoryBatchResponse r = toBatchResponse(b);
                    r.setExpiringSoon(true); // override theo ngưỡng 30 ngày
                    return r;
                }).collect(Collectors.toList());
    }

    // ── Scheduler: tự động chạy mỗi ngày lúc 0:00 ───────────────────────────
    // Lô nào còn <= 15 ngày hết hạn: set currentQuantity = 0, status = HET_HANG
    // → recalculate tổng kho sản phẩm (lô HET_HANG sẽ không được tính)

    @Scheduled(cron = "0 * * * * *")
    @Transactional
    public void autoMarkExpiringSoon() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoff = now.plusDays(15);

        List<InventoryBatch> expiring = batchRepository.findBatchesExpiringSoon(now, cutoff);
        if (expiring.isEmpty()) return;

        log.info("=== AUTO RECALCULATE STOCK: Tự động trừ kho web cho {} lô sắp hết hạn (<= 15 ngày) ===", expiring.size());

        // BƯỚC THIẾU CỦA BẠN: Phải đưa lô hàng về 0 và lưu lại trước khi tính tổng kho
        expiring.forEach(batch -> {
            //batch.setCurrentQuantity(0);
            batch.setStatus(BatchStatus.HET_HANG); 
            batchRepository.save(batch);
        });

        // Chỉ chạy dòng này để Recalculate tồn kho cho từng sản phẩm liên quan
        expiring.stream()
                .map(InventoryBatch::getProduct)
                .distinct()
                .forEach(product -> {
                    recalculateTotalStock(product);
                    productRepository.save(product);
                });
    }

    // ── Hủy lô (FE bấm nút Hủy) → xóa hẳn khỏi DB ──────────────────────────
    // Chỉ cho phép hủy lô có trạng thái HET_HANG

    @Override
    @Transactional
    public void discardBatch(Integer batchId) {
        InventoryBatch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lô hàng: " + batchId));

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime cutoff = now.plusDays(15);

        boolean isHetHang    = batch.getStatus() == BatchStatus.HET_HANG;
        boolean isExpired    = batch.getExpiryDate().isBefore(now);
        boolean isNearExpiry = batch.getExpiryDate().isBefore(cutoff);

        // Cho phép hủy: Hết hàng | Đã hết hạn | Cận date (<= 15 ngày)
        if (!isHetHang && !isExpired && !isNearExpiry) {
            throw new AppException("Chỉ được phép hủy lô đã hết hàng, hết hạn hoặc còn dưới 15 ngày");
        }

        Product product = batch.getProduct();

        // THAY BẰNG CẬP NHẬT TRẠNG THÁI VÀ TỒN KHO VỀ 0 (Dùng DA_HUY)
        batch.setCurrentQuantity(0);
        batch.setStatus(BatchStatus.DA_HUY); 
        batchRepository.save(batch);

        // Recalculate để đảm bảo nhất quán
        recalculateTotalStock(product);
        productRepository.save(product);
    }

    // ── Tính lại tổng kho ────────────────────────────────────────────────────
    // Chỉ tính lô: DANG_DUNG + còn hàng (currentQuantity > 0)
    // Lô HET_HANG đã bị set currentQuantity = 0 nên tự động không được tính

    // ── TÍNH LẠI TỔNG KHO ────────────────────────────────────────────────────
    public void recalculateTotalStock(Product product) {
        // Lấy mốc thời gian là 15 ngày tới
        LocalDateTime cutoff = LocalDateTime.now().plusDays(15);
        List<InventoryBatch> batches = batchRepository.findByProductId(product.getId());
        
        int total = batches.stream()
                .filter(b -> b.getStatus() == BatchStatus.DANG_DUNG
                          && b.getCurrentQuantity() > 0
                          && b.getExpiryDate().isAfter(cutoff)) // ĐIỂM CHỐT: Chỉ cộng dồn các lô CÒN HƠN 15 NGÀY
                .mapToInt(InventoryBatch::getCurrentQuantity)
                .sum();
                
        product.setTotalStock(total);
    }

    // ── Helper ────────────────────────────────────────────────────────────────
    // expiringSoon ở đây tính theo ngưỡng 15 ngày (sắp bị scheduler mark HET_HANG)
    // Riêng getExpiringSoonBatches sẽ override lại theo ngưỡng 30 ngày

    private InventoryBatchResponse toBatchResponse(InventoryBatch b) {
        LocalDateTime cutoff = LocalDateTime.now().plusDays(15);
        boolean expiringSoon = b.getExpiryDate().isBefore(cutoff);
        return InventoryBatchResponse.builder()
                .id(b.getId())
                .productId(b.getProduct().getId())
                .productName(b.getProduct().getName())
                .batchCode(b.getBatchCode())
                .importDate(b.getImportDate())
                .manufactureDate(b.getManufactureDate())
                .expiryDate(b.getExpiryDate())
                .importQuantity(b.getImportQuantity())
                .currentQuantity(b.getCurrentQuantity())
                .status(b.getStatus().name())
                .expiringSoon(expiringSoon)
                .build();
    }
}