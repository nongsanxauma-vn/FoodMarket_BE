package com.swd301.foodmarket.service;

import com.swd301.foodmarket.dto.request.ProductCreateRequest;
import com.swd301.foodmarket.dto.request.ProductUpdateRequest;
import com.swd301.foodmarket.entity.Product;

import java.util.List;

public interface ProductService {
    Product create(ProductCreateRequest request);

    Product update(ProductUpdateRequest request);

    void delete(Long productId);

    List<Product> getAll();
}
