package com.chocolateshop.service;

import java.util.List;

import com.chocolateshop.entity.Brand;
import com.chocolateshop.entity.Category;
import com.chocolateshop.entity.Origin;

public interface CatalogService {
    List<Category> getAllCategories();
    List<Origin> getAllOrigins();
    List<Brand> getAllBrands();
}