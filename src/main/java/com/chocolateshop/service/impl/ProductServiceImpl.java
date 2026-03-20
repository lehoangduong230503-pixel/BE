package com.chocolateshop.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.chocolateshop.dto.request.ProductRequest;
import com.chocolateshop.dto.response.PageResponse;
import com.chocolateshop.dto.response.ProductResponse;
import com.chocolateshop.entity.Brand;
import com.chocolateshop.entity.Category;
import com.chocolateshop.entity.Origin;
import com.chocolateshop.entity.Product;
import com.chocolateshop.exception.AppException;
import com.chocolateshop.exception.ResourceNotFoundException;
import com.chocolateshop.repository.BrandRepository;
import com.chocolateshop.repository.CategoryRepository;
import com.chocolateshop.repository.OriginRepository;
import com.chocolateshop.repository.ProductRepository;
import com.chocolateshop.service.ProductService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final OriginRepository originRepository;
    private final BrandRepository brandRepository;

    @Override
    public PageResponse<ProductResponse> getAllProducts(Pageable pageable) {
        // Map Java field name -> DB column name cho native query
        pageable = mapSortFields(pageable);
        return toPageResponse(productRepository.findByIsActiveTrue(pageable));
    }

    @Override
    public PageResponse<ProductResponse> getAllProductsAdmin(Pageable pageable) {
        return toPageResponse(productRepository.findAll(pageable));
    }

    @Override
    public PageResponse<ProductResponse> searchProducts(String keyword, Pageable pageable) {
        return toPageResponse(productRepository.searchByName(keyword, pageable));
    }

    @Override
    public PageResponse<ProductResponse> getProductsByCategory(Integer categoryId, Pageable pageable) {
        return toPageResponse(productRepository.findByCategoryIdAndIsActiveTrue(categoryId, pageable));
    }

    @Override
    public PageResponse<ProductResponse> getProductsByOrigin(Integer originId, Pageable pageable) {
        return toPageResponse(productRepository.findByOriginIdAndIsActiveTrue(originId, pageable));
    }

    @Override
    public ProductResponse getProductById(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với id: " + id));
        return toProductResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));
        Origin origin = originRepository.findById(request.getOriginId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy xuất xứ"));
        Brand brand = brandRepository.findById(request.getBrandId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu"));

        Product product = Product.builder()
                .sku(request.getSku()).name(request.getName()).description(request.getDescription())
                .price(request.getPrice()).mainImage(request.getMainImage()).weight(request.getWeight())
                .cacaoPercent(request.getCacaoPercent()).storageCondition(request.getStorageCondition())
                .category(category).origin(origin).brand(brand)
                .isActive(Optional.ofNullable(request.getIsActive()).orElse(true))
                .soldCount(0).totalStock(0)
                .build();
        return toProductResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public void deleteProduct(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));
        product.setIsActive(Boolean.FALSE);
        productRepository.save(product);
    }

    @Override
    @Transactional
    public ProductResponse restoreProduct(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));
        product.setIsActive(Boolean.TRUE);
        return toProductResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse uploadProductImage(Integer id, MultipartFile file) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm"));
        try {
            String uploadDir = "uploads/products/";
            Files.createDirectories(Paths.get(uploadDir));
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Files.copy(file.getInputStream(), Paths.get(uploadDir + filename), StandardCopyOption.REPLACE_EXISTING);
            product.setMainImage(uploadDir + filename);
            return toProductResponse(productRepository.save(product));
        } catch (IOException e) {
            throw new AppException("Không thể lưu file ảnh: " + e.getMessage());
        }
    }

    // ── private ───────────────────────────────────────────────────────────────

    /**
     * Map Java field name -> DB column name để dùng với nativeQuery = true
     * VD: soldCount -> sold_count, totalStock -> total_stock
     */
    private Pageable mapSortFields(Pageable pageable) {
        java.util.Map<String, String> fieldMap = new java.util.HashMap<>();
        fieldMap.put("soldCount",   "sold_count");
        fieldMap.put("totalStock",  "total_stock");
        fieldMap.put("cacaoPercent","cacao_percent");
        fieldMap.put("mainImage",   "main_image");
        fieldMap.put("categoryId",  "category_id");
        fieldMap.put("originId",    "origin_id");
        fieldMap.put("brandId",     "brand_id");

        org.springframework.data.domain.Sort sort = pageable.getSort();
        if (!sort.isSorted()) return pageable;

        java.util.List<org.springframework.data.domain.Sort.Order> orders = sort.stream()
            .map(o -> {
                String col = fieldMap.getOrDefault(o.getProperty(), o.getProperty());
                return o.isAscending()
                    ? org.springframework.data.domain.Sort.Order.asc(col)
                    : org.springframework.data.domain.Sort.Order.desc(col);
            })
            .collect(java.util.stream.Collectors.toList());

        return org.springframework.data.domain.PageRequest.of(
            pageable.getPageNumber(),
            pageable.getPageSize(),
            org.springframework.data.domain.Sort.by(orders)
        );
    }

    private ProductResponse toProductResponse(Product p) {
        return ProductResponse.builder()
                .id(p.getId()).sku(p.getSku()).name(p.getName()).description(p.getDescription())
                .price(p.getPrice()).mainImage(p.getMainImage()).weight(p.getWeight())
                .soldCount(p.getSoldCount())
                .totalStock(p.getTotalStock())
                .cacaoPercent(p.getCacaoPercent()).storageCondition(p.getStorageCondition())
                .categoryName(p.getCategory() != null ? p.getCategory().getCategoryName() : null)
                .originCountry(p.getOrigin() != null ? p.getOrigin().getCountryName() : null)
                .brandName(p.getBrand() != null ? p.getBrand().getBrandName() : null)
                .isActive(p.getIsActive())
                .build();
    }

    private PageResponse<ProductResponse> toPageResponse(Page<Product> page) {
        return PageResponse.<ProductResponse>builder()
                .content(page.getContent().stream().map(this::toProductResponse).collect(Collectors.toList()))
                .page(page.getNumber()).size(page.getSize())
                .totalElements(page.getTotalElements()).totalPages(page.getTotalPages())
                .build();
    }
}