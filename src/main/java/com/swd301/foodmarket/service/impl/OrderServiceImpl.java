package com.swd301.foodmarket.service.impl;

import com.swd301.foodmarket.dto.request.OrderCreationRequest;
import com.swd301.foodmarket.dto.request.OrderItemRequest;
import com.swd301.foodmarket.dto.request.OrderUpdateRequest;
import com.swd301.foodmarket.dto.response.OrderResponse;
import com.swd301.foodmarket.entity.Order;
import com.swd301.foodmarket.entity.OrderDetail;
import com.swd301.foodmarket.entity.Product;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.enums.OrderStatus;
import com.swd301.foodmarket.enums.UserStatus;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.mapper.OrderMapper;
import com.swd301.foodmarket.repository.OrderDetailRepository;
import com.swd301.foodmarket.repository.OrderRepository;
import com.swd301.foodmarket.repository.ProductRepository;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.service.OrderService;
import com.swd301.foodmarket.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class OrderServiceImpl implements OrderService {
    private OrderRepository orderRepository;
    private UserRepository userRepository;
    private ProductRepository productRepository;
    private OrderDetailRepository orderDetailRepository;
    private OrderMapper orderMapper;
    private UserService userService;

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

        order.setRecipientName(
                (request.getRecipientName() == null || request.getRecipientName().isBlank())
                        ? buyer.getFullName()
                        : request.getRecipientName()
        );

        order.setRecipientPhone(
                (request.getRecipientPhone() == null || request.getRecipientPhone().isBlank())
                        ? buyer.getPhoneNumber()
                        : request.getRecipientPhone()
        );

        order.setShippingAddress(
                (request.getShippingAddress() == null || request.getShippingAddress().isBlank())
                        ? buyer.getAddress()
                        : request.getShippingAddress()
        );
        order.setNote(request.getNote());
        order.setPaymentMethod(request.getPaymentMethod());
        order.setStatus(OrderStatus.PENDING);

        List<OrderDetail> orderDetails = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        User shopOwner = null;

        for (OrderItemRequest item : request.getItems()) {

            Product product = productRepository.findById(item.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (product.getStockQuantity() < item.getQuantity()) {
                throw new RuntimeException(
                        "Product " + product.getProductName() + " is out of stock"
                );
            }

            if (shopOwner == null) {
                shopOwner = product.getShopOwner();
            }

            product.setStockQuantity(
                    product.getStockQuantity() - item.getQuantity()
            );

            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setProduct(product);
            detail.setQuantity(item.getQuantity());
            detail.setUnitPrice(product.getSellingPrice());

            orderDetails.add(detail);

            totalAmount = totalAmount.add(
                    product.getSellingPrice()
                            .multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }

        BigDecimal shippingFee = BigDecimal.valueOf(15000);
        order.setShippingFee(shippingFee);
        order.setShopOwner(shopOwner);
        order.setTotalAmount(totalAmount.add(shippingFee));
        order.setOrderDetails(orderDetails);

        Order savedOrder = orderRepository.save(order);

        for (OrderDetail detail : orderDetails) {
            detail.setOrder(savedOrder);
        }

        orderDetailRepository.saveAll(orderDetails);

        productRepository.saveAll(
                orderDetails.stream()
                        .map(OrderDetail::getProduct)
                        .toList()
        );

        return orderMapper.toResponse(savedOrder);
    }

    @Override
    public OrderResponse updateOrder(Integer id, OrderUpdateRequest request) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (order.getStatus() == OrderStatus.CONFIRMED ||
                order.getStatus() == OrderStatus.CANCELLED) {
            throw new AppException(ErrorCode.INVALID_ORDER_STATUS);
        }

        if (request.getStatus() != null) {
            order.setStatus(request.getStatus());
        }

        Order savedOrder = orderRepository.save(order);

        if (savedOrder.getStatus() == OrderStatus.FAILED) {

            Integer buyerId = savedOrder.getBuyer().getId();

            long failedCount = orderRepository
                    .countByBuyerIdAndStatus(buyerId, OrderStatus.FAILED);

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

        if (order.getStatus() == OrderStatus.CONFIRMED ||
                order.getStatus() == OrderStatus.CANCELLED) {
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
