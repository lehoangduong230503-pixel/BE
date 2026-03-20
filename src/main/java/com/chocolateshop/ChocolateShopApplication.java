package com.chocolateshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ChocolateShopApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChocolateShopApplication.class, args);
    }
}
