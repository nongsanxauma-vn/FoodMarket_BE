package com.swd301.foodmarket.service.impl;

import com.swd301.foodmarket.dto.request.ProductCreateRequest;
import com.swd301.foodmarket.dto.request.ProductUpdateRequest;
import com.swd301.foodmarket.entity.Category;
import com.swd301.foodmarket.entity.Product;
import com.swd301.foodmarket.entity.ShopOwner;
import com.swd301.foodmarket.repository.CategoryRepository;
import com.swd301.foodmarket.repository.ProductRepository;
import com.swd301.foodmarket.repository.ShopOwnerRepository;
import com.swd301.foodmarket.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ShopOwnerRepository shopOwnerRepository;
    private final CategoryRepository categoryRepository;

    // CREATE
    @Override
    public Product create(ProductCreateRequest request) {

        ShopOwner shopOwner = shopOwnerRepository.findById(request.getShopId())
                .orElseThrow(() -> new RuntimeException("ShopOwner not found"));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Product product = Product.builder()
                .shopOwner(shopOwner)
                .category(category)
                .productName(request.getProductName())
                .unit(request.getUnit())
                .sellingPrice(request.getSellingPrice())
                .stockQuantity(request.getStockQuantity())
                .description(request.getDescription())
                .status(request.getStatus())
                .imageUrl(request.getImageUrl())
                .build();

        return productRepository.save(product);
    }

    // UPDATE
    @Override
    public Product update(ProductUpdateRequest request) {

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (request.getShopId() != null) {
            ShopOwner shopOwner = shopOwnerRepository.findById(request.getShopId())
                    .orElseThrow(() -> new RuntimeException("ShopOwner not found"));
            product.setShopOwner(shopOwner);
        }

        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            product.setCategory(category);
        }

        product.setProductName(request.getProductName());
        product.setUnit(request.getUnit());
        product.setSellingPrice(request.getSellingPrice());
        product.setStockQuantity(request.getStockQuantity());
        product.setDescription(request.getDescription());
        product.setStatus(request.getStatus());
        product.setImageUrl(request.getImageUrl());

        return productRepository.save(product);
    }

    // DELETE
    @Override
    public void delete(Long productId) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        productRepository.delete(product);
    }


    @Override
    public List<Product> getAll() {
        return productRepository.findAll();
    }
}