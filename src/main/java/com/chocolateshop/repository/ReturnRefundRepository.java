package com.chocolateshop.repository;

import com.chocolateshop.entity.ReturnRefund;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ReturnRefundRepository extends JpaRepository<ReturnRefund, Integer> {
    Optional<ReturnRefund> findByOrderId(Integer orderId);
    List<ReturnRefund> findByHandledById(Integer staffId);
}
