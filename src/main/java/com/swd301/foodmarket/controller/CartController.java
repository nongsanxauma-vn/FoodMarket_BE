package com.swd301.foodmarket.controller;

import com.swd301.foodmarket.dto.request.AddCartItemRequest;
import com.swd301.foodmarket.dto.response.ApiResponse;
import com.swd301.foodmarket.dto.response.CartResponse;
import com.swd301.foodmarket.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public ApiResponse<CartResponse> addToCart(@RequestBody AddCartItemRequest request) {

        return ApiResponse.<CartResponse>builder()
                .result(cartService.addToCart(request))
                .build();
    }

    @GetMapping
    public ApiResponse<CartResponse> getCart() {

        return ApiResponse.<CartResponse>builder()
                .result(cartService.getCart())
                .build();
    }

    @PutMapping("/quantity")
    public ApiResponse<CartResponse> updateQuantity(
            @RequestParam Integer productId,
            @RequestParam Integer quantity
    ) {

        return ApiResponse.<CartResponse>builder()
                .result(cartService.updateQuantity(productId, quantity))
                .build();
    }

    @DeleteMapping("/item/{productId}")
    public ApiResponse<String> removeItem(@PathVariable Integer productId) {

        cartService.removeItem(productId);

        return ApiResponse.<String>builder()
                .result("Item removed from cart")
                .build();
    }

    @DeleteMapping("/clear")
    public ApiResponse<String> clearCart() {

        cartService.clearCart();

        return ApiResponse.<String>builder()
                .result("Cart cleared")
                .build();
    }
}