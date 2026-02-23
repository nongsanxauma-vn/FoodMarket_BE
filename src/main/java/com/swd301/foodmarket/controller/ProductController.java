package com.swd301.foodmarket.controller;

import com.swd301.foodmarket.dto.request.ProductCreateRequest;
import com.swd301.foodmarket.dto.request.ProductUpdateRequest;
import com.swd301.foodmarket.dto.response.ApiResponse;
import com.swd301.foodmarket.entity.Product;
import com.swd301.foodmarket.service.ProductService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProductController {

    ProductService productService;


    @GetMapping
    public List<Product> getAll() {
        return productService.getAll();
    }



    @PostMapping
    public ApiResponse<Product> createProduct(
            @RequestBody @Valid ProductCreateRequest request
    ) {
        log.info("Create product name={}, shopId={}",
                request.getProductName(), request.getShopId());

        return ApiResponse.<Product>builder()
                .result(productService.create(request))
                .build();
    }



    @PutMapping
    public ApiResponse<Product> updateProduct(
            @RequestBody @Valid ProductUpdateRequest request
    ) {
        log.info("Update product id={}", request.getProductId());

        return ApiResponse.<Product>builder()
                .result(productService.update(request))
                .build();
    }



    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProduct(
            @PathVariable Long id
    ) {
        log.info("Delete product id={}", id);

        productService.delete(id);

        return ApiResponse.<Void>builder()
                .message("PRODUCT_DELETED")
                .build();
    }
}