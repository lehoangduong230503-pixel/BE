package com.chocolateshop.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.chocolateshop.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Dùng nativeQuery=true để tránh vấn đề Boolean trong JPQL
    @Query(value = "SELECT * FROM products WHERE is_active = 1 OR is_active IS NULL",
           countQuery = "SELECT COUNT(*) FROM products WHERE is_active = 1 OR is_active IS NULL",
           nativeQuery = true)
    Page<Product> findByIsActiveTrue(Pageable pageable);

    @Query(value = "SELECT * FROM products WHERE category_id = :catId AND (is_active = 1 OR is_active IS NULL)",
           countQuery = "SELECT COUNT(*) FROM products WHERE category_id = :catId AND (is_active = 1 OR is_active IS NULL)",
           nativeQuery = true)
    Page<Product> findByCategoryIdAndIsActiveTrue(@Param("catId") Integer categoryId, Pageable pageable);

    @Query(value = "SELECT * FROM products WHERE origin_id = :originId AND (is_active = 1 OR is_active IS NULL)",
           countQuery = "SELECT COUNT(*) FROM products WHERE origin_id = :originId AND (is_active = 1 OR is_active IS NULL)",
           nativeQuery = true)
    Page<Product> findByOriginIdAndIsActiveTrue(@Param("originId") Integer originId, Pageable pageable);

    @Query(value = "SELECT * FROM products WHERE LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')) AND (is_active = 1 OR is_active IS NULL)",
           countQuery = "SELECT COUNT(*) FROM products WHERE LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')) AND (is_active = 1 OR is_active IS NULL)",
           nativeQuery = true)
    Page<Product> searchByName(@Param("keyword") String keyword, Pageable pageable);
}
