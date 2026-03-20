package com.chocolateshop.controller;

import com.chocolateshop.dto.request.ProductRequest;
import com.chocolateshop.dto.response.ApiResponse;
import com.chocolateshop.dto.response.PageResponse;
import com.chocolateshop.dto.response.ProductResponse;
import com.chocolateshop.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // ── PUBLIC ────────────────────────────────────────────────────────────────

    @GetMapping("/products")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(ApiResponse.success(productService.getAllProducts(pageable)));
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.success(productService.getProductById(id)));
    }

    @GetMapping("/products/search")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return ResponseEntity.ok(ApiResponse.success(productService.searchProducts(keyword, PageRequest.of(page, size))));
    }

    /** FE dùng để filter sản phẩm theo danh mục */
    @GetMapping("/products/category/{categoryId}")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getByCategory(
            @PathVariable Integer categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                productService.getProductsByCategory(categoryId, PageRequest.of(page, size))));
    }

    /** FE dùng để filter sản phẩm theo xuất xứ */
    @GetMapping("/products/origin/{originId}")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getByOrigin(
            @PathVariable Integer originId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                productService.getProductsByOrigin(originId, PageRequest.of(page, size))));
    }

    // ── ADMIN / STAFF ─────────────────────────────────────────────────────────

    @GetMapping("/admin/products")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<ProductResponse>>> getAllAdmin(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "200") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(ApiResponse.success(productService.getAllProductsAdmin(pageable)));
    }

    @PostMapping("/admin/products")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Thêm sản phẩm thành công", productService.createProduct(request)));
    }

    /** Ẩn sản phẩm (isActive = false) */
    @DeleteMapping("/admin/products/{id}")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Integer id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Đã ẩn sản phẩm thành công", null));
    }

    /** Hiện lại sản phẩm đã ẩn (isActive = true) */
    @PatchMapping("/admin/products/{id}/restore")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> restore(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.success("Đã hiện sản phẩm thành công", productService.restoreProduct(id)));
    }

    /** Upload ảnh sản phẩm */
    @PostMapping("/admin/products/{id}/image")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> uploadImage(
            @PathVariable Integer id, @RequestParam MultipartFile file) {
        return ResponseEntity.ok(ApiResponse.success("Tải ảnh thành công", productService.uploadProductImage(id, file)));
    }
}
