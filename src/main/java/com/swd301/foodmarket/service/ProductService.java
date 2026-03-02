package com.swd301.foodmarket.service;

import com.swd301.foodmarket.dto.request.ProductCreationRequest;
import com.swd301.foodmarket.dto.request.ProductUpdateRequest;
import com.swd301.foodmarket.dto.response.ProductResponse;
import com.swd301.foodmarket.entity.Product;

import java.util.List;

public interface ProductService {
    ProductResponse createProduct(ProductCreationRequest request);

    ProductResponse  updateProduct(Integer id,ProductUpdateRequest request);

    void deleteProduct(Integer id);

    List<ProductResponse> getAll();

    // get by id
    ProductResponse getById(Integer id);

     List<ProductResponse> getByShopId(Integer shopId);
}
