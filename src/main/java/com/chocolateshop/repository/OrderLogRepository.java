package com.chocolateshop.repository;

import com.chocolateshop.entity.OrderLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderLogRepository extends JpaRepository<OrderLog, Integer> {
    List<OrderLog> findByOrderIdOrderByLogTimeDesc(Integer orderId);
}
