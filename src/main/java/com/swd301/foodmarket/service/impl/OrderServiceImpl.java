package com.swd301.foodmarket.service.impl;

import com.swd301.foodmarket.dto.request.OrderCreationRequest;
import com.swd301.foodmarket.dto.request.OrderItemRequest;
import com.swd301.foodmarket.dto.request.OrderUpdateRequest;
import com.swd301.foodmarket.dto.response.OrderResponse;
import com.swd301.foodmarket.entity.*;
import com.swd301.foodmarket.enums.OrderStatus;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.mapper.OrderMapper;
import com.swd301.foodmarket.repository.*;
import com.swd301.foodmarket.service.CartService;
import com.swd301.foodmarket.service.OrderService;
import com.swd301.foodmarket.service.UserService;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class OrderServiceImpl implements OrderService {

    OrderRepository orderRepository;
    UserRepository userRepository;
    ProductRepository productRepository;
    MysteryBoxRepository mysteryBoxRepository;
    OrderDetailRepository orderDetailRepository;
    OrderMapper orderMapper;
    UserService userService;
    CartService cartService;

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    public List<OrderResponse> getOrdersByUserId(Integer userId) {
        return orderRepository.findByBuyerId(userId)
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    public OrderResponse createOrder(OrderCreationRequest request) {

        User buyer = getCurrentUser();

        Order order = new Order();
        order.setBuyer(buyer);
        order.setRecipientName(getOrDefault(request.getRecipientName(), buyer.getFullName()));
        order.setRecipientPhone(getOrDefault(request.getRecipientPhone(), buyer.getPhoneNumber()));
        order.setShippingAddress(getOrDefault(request.getShippingAddress(), buyer.getAddress()));
        order.setNote(request.getNote());
        order.setPaymentMethod(request.getPaymentMethod());
        order.setStatus(OrderStatus.PENDING);

        List<OrderDetail> orderDetails = new ArrayList<>();
        List<MysteryBox> mysteryBoxes = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        User shopOwner = null;

        for (OrderItemRequest item : request.getItems()) {

            if (item.getMysteryBoxId() != null) {
                // ── Xử lý túi mù ─────────────────────────────────────
                MysteryBox box = mysteryBoxRepository.findById(item.getMysteryBoxId())
                        .orElseThrow(() -> new RuntimeException("Mystery box not found: " + item.getMysteryBoxId()));

                // Lấy shopOwner từ túi mù nếu chưa có
                if (shopOwner == null && box.getShopOwner() != null) {
                    shopOwner = box.getShopOwner();
                }

                // Gắn order vào mystery box (theo thiết kế entity: MysteryBox có order_id)
                box.setOrder(order);
                mysteryBoxes.add(box);

                // Tính tiền: price * quantity
                if (box.getPrice() != null) {
                    totalAmount = totalAmount.add(
                            box.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                    );
                }

            } else if (item.getProductId() != null) {
                // ── Xử lý sản phẩm thường (giữ nguyên logic cũ) ─────
                Product product = productRepository.findById(item.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found: " + item.getProductId()));

                if (product.getStockQuantity() < item.getQuantity()) {
                    throw new RuntimeException(
                            "Product " + product.getProductName() + " is out of stock"
                    );
                }

                if (shopOwner == null) {
                    shopOwner = product.getShopOwner();
                }


                OrderDetail detail = new OrderDetail();
                detail.setOrder(order);
                detail.setProduct(product);
                detail.setQuantity(item.getQuantity());
                detail.setUnitPrice(product.getSellingPrice());
                orderDetails.add(detail);

                totalAmount = totalAmount.add(
                        product.getSellingPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                );

            } else {
                throw new RuntimeException("OrderItemRequest must have either productId or mysteryBoxId");
            }
        }

        BigDecimal shippingFee = BigDecimal.valueOf(15000);
        order.setShippingFee(shippingFee);
        order.setShopOwner(shopOwner);
        order.setTotalAmount(totalAmount.add(shippingFee));
        order.setOrderDetails(orderDetails);
        order.setMysteryBoxes(mysteryBoxes);

        // Lưu order trước để có ID
        Order savedOrder = orderRepository.save(order);

        // Lưu OrderDetail (sản phẩm thường)
        if (!orderDetails.isEmpty()) {
            for (OrderDetail detail : orderDetails) {
                detail.setOrder(savedOrder);
            }
            orderDetailRepository.saveAll(orderDetails);


        }

        // Lưu MysteryBox (gắn order_id)
        if (!mysteryBoxes.isEmpty()) {
            for (MysteryBox box : mysteryBoxes) {
                box.setOrder(savedOrder);
            }
            mysteryBoxRepository.saveAll(mysteryBoxes);
        }
        cartService.clearCart();

        return orderMapper.toResponse(savedOrder);
    }

    @Transactional
    @Override
    public OrderResponse updateOrder(Integer id, OrderUpdateRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (request.getStatus() != null) {

            // Khi xác nhận đơn → trừ stock
            if (request.getStatus() == OrderStatus.CONFIRMED
                    && order.getStatus() != OrderStatus.CONFIRMED) {

                for (OrderDetail detail : order.getOrderDetails()) {

                    Product product = detail.getProduct();

                    if (product.getStockQuantity() < detail.getQuantity()) {
                        throw new RuntimeException(
                                "Product " + product.getProductName() + " is out of stock"
                        );
                    }

                    product.setStockQuantity(
                            product.getStockQuantity() - detail.getQuantity()
                    );
                }

                productRepository.saveAll(
                        order.getOrderDetails()
                                .stream()
                                .map(OrderDetail::getProduct)
                                .toList()
                );
            }

            // Khi huỷ đơn → trả lại stock
            if (request.getStatus() == OrderStatus.CANCELLED
                    && order.getStatus() == OrderStatus.CONFIRMED) {

                for (OrderDetail detail : order.getOrderDetails()) {

                    Product product = detail.getProduct();

                    product.setStockQuantity(
                            product.getStockQuantity() + detail.getQuantity()
                    );
                }

                productRepository.saveAll(
                        order.getOrderDetails()
                                .stream()
                                .map(OrderDetail::getProduct)
                                .toList()
                );
            }

            order.setStatus(request.getStatus());
        }

        Order savedOrder = orderRepository.save(order);

        if (savedOrder.getStatus() == OrderStatus.FAILED) {
            Integer buyerId = savedOrder.getBuyer().getId();
            long failedCount = orderRepository.countByBuyerIdAndStatus(buyerId, OrderStatus.FAILED);
            if (failedCount >= 3) {
                userService.deactivateUser(buyerId);
                log.info("User {} has been auto locked due to 3 FAILED orders", buyerId);
            }
        }

        return orderMapper.toResponse(savedOrder);
    }

    @Override
    public void deleteOrder(Integer id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        User currentUser = getCurrentUser();
        if (!order.getShopOwner().getId().equals(currentUser.getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        if (order.getStatus() == OrderStatus.PENDING ) {
            throw new AppException(ErrorCode.INVALID_ORDER_STATUS);
        }

        orderDetailRepository.deleteAll(order.getOrderDetails());
        orderRepository.delete(order);
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }

    private String getOrDefault(String input, String defaultValue) {
        return (input == null || input.isBlank()) ? defaultValue : input;
    }
}