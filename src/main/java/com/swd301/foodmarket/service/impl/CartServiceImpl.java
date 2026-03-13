package com.swd301.foodmarket.service.impl;

import com.swd301.foodmarket.dto.request.AddCartItemRequest;
import com.swd301.foodmarket.dto.response.CartResponse;
import com.swd301.foodmarket.entity.Cart;
import com.swd301.foodmarket.entity.CartItem;
import com.swd301.foodmarket.entity.MysteryBox;
import com.swd301.foodmarket.entity.Product;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.mapper.CartMapper;
import com.swd301.foodmarket.repository.CartItemRepository;
import com.swd301.foodmarket.repository.CartRepository;
import com.swd301.foodmarket.repository.MysteryBoxRepository;
import com.swd301.foodmarket.repository.ProductRepository;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final MysteryBoxRepository mysteryBoxRepository;
    private final CartMapper cartMapper;
    private final UserRepository userRepository;

    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });
    }

    @Override
    public CartResponse addToCart(AddCartItemRequest request) {
        User user = getCurrentUser();
        Cart cart = getOrCreateCart(user);

        if (request.getMysteryBoxId() != null) {
            // ── Thêm túi mù ──────────────────────────────────────────
            MysteryBox box = mysteryBoxRepository.findById(request.getMysteryBoxId())
                    .orElseThrow(() -> new AppException(ErrorCode.MYSTERY_BOX_NOT_FOUND));

            CartItem item = cartItemRepository
                    .findByCartAndMysteryBox(cart, box)
                    .orElse(null);

            if (item != null) {
                item.setQuantity(item.getQuantity() + request.getQuantity());
            } else {
                item = new CartItem();
                item.setCart(cart);
                item.setMysteryBox(box);
                item.setProduct(null);
                item.setQuantity(request.getQuantity());
            }
            cartItemRepository.save(item);

        } else if (request.getProductId() != null) {
            // ── Thêm sản phẩm thường (giữ nguyên logic cũ) ──────────
            Product product = productRepository.findById(request.getProductId())
                    .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND));

            CartItem item = cartItemRepository
                    .findByCartAndProduct(cart, product)
                    .orElse(null);

            if (item != null) {
                item.setQuantity(item.getQuantity() + request.getQuantity());
            } else {
                item = new CartItem();
                item.setCart(cart);
                item.setProduct(product);
                item.setMysteryBox(null);
                item.setQuantity(request.getQuantity());
            }
            cartItemRepository.save(item);

        } else {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        return getCart();
    }

    @Override
    public CartResponse updateQuantity(Integer productId, Integer quantity) {
        User user = getCurrentUser();
        Cart cart = getOrCreateCart(user);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        CartItem item = cartItemRepository.findByCartAndProduct(cart, product)
                .orElseThrow(() -> new RuntimeException("Item not in cart"));

        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }

        return getCart();
    }

    @Override
    public CartResponse updateMysteryBoxQuantity(Integer mysteryBoxId, Integer quantity) {
        User user = getCurrentUser();
        Cart cart = getOrCreateCart(user);

        MysteryBox box = mysteryBoxRepository.findById(mysteryBoxId)
                .orElseThrow(() -> new RuntimeException("Mystery box not found"));

        CartItem item = cartItemRepository.findByCartAndMysteryBox(cart, box)
                .orElseThrow(() -> new RuntimeException("Mystery box not in cart"));

        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }

        return getCart();
    }

    @Override
    public void removeItem(Integer productId) {
        User user = getCurrentUser();
        Cart cart = getOrCreateCart(user);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        CartItem item = cartItemRepository.findByCartAndProduct(cart, product)
                .orElseThrow(() -> new RuntimeException("Item not found in cart"));

        cartItemRepository.delete(item);
    }

    @Override
    public void removeMysteryBox(Integer mysteryBoxId) {
        User user = getCurrentUser();
        Cart cart = getOrCreateCart(user);

        MysteryBox box = mysteryBoxRepository.findById(mysteryBoxId)
                .orElseThrow(() -> new RuntimeException("Mystery box not found"));

        CartItem item = cartItemRepository.findByCartAndMysteryBox(cart, box)
                .orElseThrow(() -> new RuntimeException("Mystery box not found in cart"));

        cartItemRepository.delete(item);
    }

    @Override
    public void clearCart() {
        User user = getCurrentUser();
        Cart cart = getOrCreateCart(user);
        List<CartItem> items = cartItemRepository.findByCart(cart);
        cartItemRepository.deleteAll(items);
    }

    @Override
    public CartResponse getCart() {
        User user = getCurrentUser();
        Cart cart = getOrCreateCart(user);
        List<CartItem> items = cartItemRepository.findByCart(cart);
        cart.setItems(items);

        CartResponse response = cartMapper.toResponse(cart);

        // Tính tổng tiền: cộng cả sản phẩm thường lẫn túi mù
        BigDecimal totalAmount = items.stream()
                .map(item -> {
                    if (item.getMysteryBox() != null && item.getMysteryBox().getPrice() != null) {
                        // Túi mù
                        return item.getMysteryBox().getPrice()
                                .multiply(BigDecimal.valueOf(item.getQuantity()));
                    } else if (item.getProduct() != null && item.getProduct().getSellingPrice() != null) {
                        // Sản phẩm thường
                        return item.getProduct().getSellingPrice()
                                .multiply(BigDecimal.valueOf(item.getQuantity()));
                    }
                    return BigDecimal.ZERO;
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        response.setTotalAmount(totalAmount);

        return response;
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }
}