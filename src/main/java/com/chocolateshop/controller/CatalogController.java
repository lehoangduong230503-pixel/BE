package com.chocolateshop.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chocolateshop.dto.response.ApiResponse;
import com.chocolateshop.dto.response.ShippingZoneResponse;
import com.chocolateshop.entity.Brand;
import com.chocolateshop.entity.Category;
import com.chocolateshop.entity.Origin;
import com.chocolateshop.service.CatalogService;
import com.chocolateshop.service.ShippingZoneService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;
    private final ShippingZoneService shippingZoneService;

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<Category>>> getCategories() {
        return ResponseEntity.ok(ApiResponse.success(catalogService.getAllCategories()));
    }

    @GetMapping("/origins")
    public ResponseEntity<ApiResponse<List<Origin>>> getOrigins() {
        return ResponseEntity.ok(ApiResponse.success(catalogService.getAllOrigins()));
    }

    @GetMapping("/brands")
    public ResponseEntity<ApiResponse<List<Brand>>> getBrands() {
        return ResponseEntity.ok(ApiResponse.success(catalogService.getAllBrands()));
    }

    @GetMapping("/shipping-zones")
    public ResponseEntity<ApiResponse<List<ShippingZoneResponse>>> getShippingZones() {
        return ResponseEntity.ok(ApiResponse.success(shippingZoneService.getAllZones()));
    }
}