package com.swd301.foodmarket.controller;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.swd301.foodmarket.dto.request.ProductCreationRequest;
import com.swd301.foodmarket.dto.request.ProductUpdateRequest;
import com.swd301.foodmarket.dto.response.ApiResponse;
import com.swd301.foodmarket.dto.response.ProductResponse;
import com.swd301.foodmarket.entity.Product;
import com.swd301.foodmarket.service.ProductService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProductController {
    ProductService productService;


    @GetMapping
    public ApiResponse<List<ProductResponse>> getAll() {
        return ApiResponse.<List<ProductResponse>>builder()
                .result(productService.getAll())
                .build();
    }



    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<ProductResponse> createProduct(
            @RequestPart("data") String data,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) throws Exception {

        ObjectMapper objectMapper = new ObjectMapper();
        ProductCreationRequest request =
                objectMapper.readValue(data, ProductCreationRequest.class);

        return ApiResponse.<ProductResponse>builder()
                .result(productService.createProduct(request, image))
                .build();
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<ProductResponse> updateProduct(
            @PathVariable Integer id,
            @RequestPart("data") String data,
            @RequestPart(value = "image", required = false) MultipartFile image
    ) throws Exception {

        ObjectMapper objectMapper = new ObjectMapper();
        ProductUpdateRequest request =
                objectMapper.readValue(data, ProductUpdateRequest.class);

        return ApiResponse.<ProductResponse>builder()
                .result(productService.updateProduct(id, request, image))
                .build();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProduct(
            @PathVariable Integer id
    ) {
        log.info("Delete product id={}", id);

        productService.deleteProduct(id);

        return ApiResponse.<Void>builder()
                .message("PRODUCT_DELETED")
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductResponse> getById(@PathVariable Integer id) {
        return ApiResponse.<ProductResponse>builder()
                .result(productService.getById(id))
                .build();
    }

    // GET /products/shop/{shopId}
    @GetMapping("/shop/{shopId}")
    public ApiResponse<List<ProductResponse>> getByShopId(@PathVariable Integer shopId) {
        return ApiResponse.<List<ProductResponse>>builder()
                .result(productService.getByShopId(shopId))
                .build();
    }
}
