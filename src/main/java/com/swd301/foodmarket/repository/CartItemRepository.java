package com.swd301.foodmarket.repository;

import com.swd301.foodmarket.entity.Cart;
import com.swd301.foodmarket.entity.CartItem;
import com.swd301.foodmarket.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem,Integer> {
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);

    List<CartItem> findByCart(Cart cart);
}
