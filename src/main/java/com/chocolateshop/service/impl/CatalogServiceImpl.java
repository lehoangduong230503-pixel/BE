package com.chocolateshop.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.chocolateshop.entity.Brand;
import com.chocolateshop.entity.Category;
import com.chocolateshop.entity.Origin;
import com.chocolateshop.repository.BrandRepository;
import com.chocolateshop.repository.CategoryRepository;
import com.chocolateshop.repository.OriginRepository;
import com.chocolateshop.service.CatalogService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CatalogServiceImpl implements CatalogService {

    private final CategoryRepository categoryRepository;
    private final OriginRepository originRepository;
    private final BrandRepository brandRepository;

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public List<Origin> getAllOrigins() {
        return originRepository.findAll();
    }

    @Override
    public List<Brand> getAllBrands() {
        return brandRepository.findAll();
    }
}