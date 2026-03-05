package com.swd301.foodmarket.mapper;

import com.swd301.foodmarket.dto.response.CartItemResponse;
import com.swd301.foodmarket.dto.response.CartResponse;
import com.swd301.foodmarket.entity.Cart;
import com.swd301.foodmarket.entity.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CartMapper {
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.productName")
    @Mapping(target = "price", source = "product.sellingPrice")
    CartItemResponse toItemResponse(CartItem item);

    List<CartItemResponse> toItemResponseList(List<CartItem> items);

    @Mapping(target = "cartId", source = "id")
    @Mapping(target = "items", source = "items")
    CartResponse toResponse(Cart cart);
}
