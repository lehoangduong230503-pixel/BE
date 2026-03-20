package com.chocolateshop.util;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

import com.chocolateshop.repository.OrderRepository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OrderCodeGenerator {

    private final OrderRepository orderRepository;
    private final AtomicInteger counter = new AtomicInteger(1);

    @PostConstruct
    public void init() {
        // Lấy số thứ tự lớn nhất từ DB để tránh trùng sau restart
        orderRepository.findAll().stream()
            .map(o -> o.getOrderCode())
            .filter(code -> code != null && code.startsWith("SOC-"))
            .mapToInt(code -> {
                try {
                    return Integer.parseInt(code, 4, code.length(), 10);
                } catch (NumberFormatException e) {
                    return 0;
                }
            })
            .max()
            .ifPresent(max -> counter.set(max + 1));
    }

    public String generate() {
        return String.format("SOC-%03d", counter.getAndIncrement());
    }
}