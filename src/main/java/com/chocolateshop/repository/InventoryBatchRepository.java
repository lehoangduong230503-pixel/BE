package com.chocolateshop.repository;

import com.chocolateshop.entity.InventoryBatch;
import com.chocolateshop.enums.BatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface InventoryBatchRepository extends JpaRepository<InventoryBatch, Integer> {

    // FEFO: Lấy lô theo hạn sử dụng gần nhất còn hàng
    @Query("SELECT b FROM InventoryBatch b WHERE b.product.id = :productId AND b.status = 'DANG_DUNG' AND b.currentQuantity > 0 ORDER BY b.expiryDate ASC")
    List<InventoryBatch> findAvailableBatchesByProductIdFEFO(@Param("productId") Integer productId);

    // Cảnh báo hàng sắp hết hạn (dưới 30 ngày)
    @Query("SELECT b FROM InventoryBatch b WHERE b.expiryDate BETWEEN :now AND :warningDate AND b.status = 'DANG_DUNG' AND b.currentQuantity > 0")
    List<InventoryBatch> findBatchesExpiringSoon(@Param("now") LocalDateTime now, @Param("warningDate") LocalDateTime warningDate);

    List<InventoryBatch> findByProductId(Integer productId);

    List<InventoryBatch> findByStatus(BatchStatus status);
}
