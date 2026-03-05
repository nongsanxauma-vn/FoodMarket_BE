package com.swd301.foodmarket.service;

import com.swd301.foodmarket.dto.request.AddCartItemRequest;
import com.swd301.foodmarket.dto.response.CartResponse;

public interface CartService {
    CartResponse addToCart(AddCartItemRequest request);

    CartResponse getCart();

    CartResponse updateQuantity(Integer productId, Integer quantity);

    void removeItem(Integer productId);

    void clearCart();
}
