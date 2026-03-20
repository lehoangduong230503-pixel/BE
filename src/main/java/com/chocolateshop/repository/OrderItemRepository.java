package com.chocolateshop.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.chocolateshop.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {
    List<OrderItem> findByOrderId(Integer orderId);

    @Query("SELECT oi FROM OrderItem oi JOIN oi.order o WHERE o.createdAt BETWEEN :start AND :end")
    List<OrderItem> findByOrderDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    // Gỡ FK batch_id trước khi xóa lô hàng
    @Modifying
    @Transactional
    @Query("UPDATE OrderItem oi SET oi.batch = NULL WHERE oi.batch.id = :batchId")
    void detachBatch(@Param("batchId") Integer batchId);
}