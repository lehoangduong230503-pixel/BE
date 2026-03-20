package com.chocolateshop.service;

import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.chocolateshop.dto.request.ProductRequest;
import com.chocolateshop.dto.response.PageResponse;
import com.chocolateshop.dto.response.ProductResponse;

public interface ProductService {
    PageResponse<ProductResponse> getAllProducts(Pageable pageable);
    PageResponse<ProductResponse> getAllProductsAdmin(Pageable pageable);
    PageResponse<ProductResponse> searchProducts(String keyword, Pageable pageable);
    PageResponse<ProductResponse> getProductsByCategory(Integer categoryId, Pageable pageable);
    PageResponse<ProductResponse> getProductsByOrigin(Integer originId, Pageable pageable);
    ProductResponse getProductById(Integer id);

    // Staff + Admin
    ProductResponse createProduct(ProductRequest request);
    void deleteProduct(Integer id);
    ProductResponse restoreProduct(Integer id);
    ProductResponse uploadProductImage(Integer id, MultipartFile file);
}
