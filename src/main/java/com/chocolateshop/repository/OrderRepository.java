package com.chocolateshop.repository;

import com.chocolateshop.entity.Order;
import com.chocolateshop.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Integer> {
    Optional<Order> findByOrderCode(String orderCode);
    Page<Order> findByUserId(Integer userId, Pageable pageable);
    Page<Order> findByUserIdAndOrderStatus(Integer userId, OrderStatus status, Pageable pageable);
    List<Order> findByOrderStatus(OrderStatus status);
    Page<Order> findByOrderStatus(OrderStatus status, Pageable pageable);

    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :start AND :end")
    List<Order> findByDateRange(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT o FROM Order o WHERE DATE(o.createdAt) = DATE(:date)")
    List<Order> findByDate(@Param("date") LocalDateTime date);
}
