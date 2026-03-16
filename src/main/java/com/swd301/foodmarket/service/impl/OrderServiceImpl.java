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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    ProductMysteryRepository productMysteryRepository;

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

    @Transactional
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
        List<OrderMysteryBox> mysteryBoxes = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        User shopOwner = null;

        for (OrderItemRequest item : request.getItems()) {

            // ================= PRODUCT =================
            if (item.getProductId() != null) {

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
            }

            // ================= MYSTERY BOX =================
            else if (item.getMysteryBoxId() != null) {

                MysteryBox box = mysteryBoxRepository.findById(item.getMysteryBoxId())
                        .orElseThrow(() -> new AppException(ErrorCode.MYSTERY_BOX_NOT_FOUND));

                if (!Boolean.TRUE.equals(box.getIsActive())) {
                    throw new AppException(ErrorCode.MYSTERY_BOX_NOT_AVAILABLE);
                }

                validateMysteryBoxStock(box, item.getQuantity());

                if (shopOwner == null && box.getShopOwner() != null) {
                    shopOwner = box.getShopOwner();
                }

                OrderMysteryBox orderBox = OrderMysteryBox.builder()
                        .order(order)
                        .mysteryBox(box)
                        .quantity(item.getQuantity())
                        .build();

                mysteryBoxes.add(orderBox);

                if (box.getPrice() != null) {
                    totalAmount = totalAmount.add(
                            box.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                    );
                }
            }

            else {
                throw new RuntimeException("OrderItemRequest must have either productId or mysteryBoxId");
            }
        }

        BigDecimal shippingFee = BigDecimal.valueOf(15000);

        order.setShippingFee(shippingFee);
        order.setShopOwner(shopOwner);
        order.setTotalAmount(totalAmount.add(shippingFee));
        order.setOrderDetails(orderDetails);
        order.setMysteryBoxes(mysteryBoxes);

        Order savedOrder = orderRepository.save(order);

        if (!orderDetails.isEmpty()) {
            for (OrderDetail detail : orderDetails) {
                detail.setOrder(savedOrder);
            }
            orderDetailRepository.saveAll(orderDetails);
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

            // ================= CONFIRMED =================
            if (request.getStatus() == OrderStatus.CONFIRMED
                    && order.getStatus() != OrderStatus.CONFIRMED) {

                List<Product> productsToUpdate = new ArrayList<>();

                // -------- PRODUCT THƯỜNG --------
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

                    productsToUpdate.add(product);
                }

                // -------- MYSTERY BOX --------
                for (OrderMysteryBox orderBox : order.getMysteryBoxes()) {

                    MysteryBox box = orderBox.getMysteryBox();
                    int boxQuantity = orderBox.getQuantity();

                    List<ProductMystery> productMysteries =
                            productMysteryRepository.findByMysteryBox_Id(box.getId());

                    log.info("Processing mystery box: {}, ProductMysteries count: {}",
                            box.getId(), productMysteries.size());

                    boolean outOfStock = false;

                    for (ProductMystery pm : productMysteries) {

                        Product product = pm.getProduct();

                        int required = pm.getQuantity() * boxQuantity;

                        if (product.getStockQuantity() < required) {
                            outOfStock = true;
                            break;
                        }
                    }

                    // nếu thiếu stock → xoá box
                    if (outOfStock) {

                        log.warn("MysteryBox {} is out of stock -> disabling", box.getId());

                        box.setIsActive(false);

                        mysteryBoxRepository.save(box);

                        continue;
                    }

                    for (ProductMystery pm : productMysteries) {
                        Product product = pm.getProduct();
                        int required = pm.getQuantity() * boxQuantity;

                        log.info("Reducing stock for product: {}, from {} to {}",
                                product.getProductName(), product.getStockQuantity(),
                                product.getStockQuantity() - required);

                        product.setStockQuantity(
                                product.getStockQuantity() - required

                        );

                        productsToUpdate.add(product);
                        checkMysteryBoxAvailability(product);
                    }
                }

                productRepository.saveAll(productsToUpdate);
            }

            // ================= CANCELLED =================
            if (request.getStatus() == OrderStatus.CANCELLED
                    && order.getStatus() == OrderStatus.CONFIRMED) {

                Map<Integer, Product> productsToUpdate = new HashMap<>();

                for (OrderDetail detail : order.getOrderDetails()) {

                    Product product = detail.getProduct();

                    product.setStockQuantity(
                            product.getStockQuantity() + detail.getQuantity()
                    );

                    productsToUpdate.put(product.getId(), product);
                }

                for (OrderMysteryBox orderBox : order.getMysteryBoxes()) {

                    MysteryBox box = orderBox.getMysteryBox();
                    int boxQuantity = orderBox.getQuantity();

                    List<ProductMystery> productMysteries =
                            productMysteryRepository.findByMysteryBox_Id(box.getId());

                    for (ProductMystery pm : productMysteries) {

                        Product product = pm.getProduct();

                        int restore = pm.getQuantity() * boxQuantity;

                        product.setStockQuantity(
                                product.getStockQuantity() + restore
                        );

                        productsToUpdate.put(product.getId(), product);
                    }
                }

                productRepository.saveAll(productsToUpdate.values());
            }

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

        if (order.getStatus() != OrderStatus.PENDING) {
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


    private void validateMysteryBoxStock(MysteryBox box, Integer quantity) {

        List<ProductMystery> items =
                productMysteryRepository.findByMysteryBox_Id(box.getId());

        for (ProductMystery item : items) {

            Product product = item.getProduct();

            int requiredQuantity = item.getQuantity() * quantity;

            if (product.getStockQuantity() < requiredQuantity) {

                throw new AppException(ErrorCode.MYSTERY_BOX_OUT_OF_STOCK);
            }
        }
    }

    private void checkMysteryBoxAvailability(Product product) {

        List<ProductMystery> relations =
                productMysteryRepository.findByProduct_Id(product.getId());

        for (ProductMystery pm : relations) {

            MysteryBox box = pm.getMysteryBox();
            if (!Boolean.TRUE.equals(box.getIsActive())) {
                continue;
            }

            List<ProductMystery> items =
                    productMysteryRepository.findByMysteryBox_Id(box.getId());

            boolean outOfStock = false;

            for (ProductMystery item : items) {

                Product p = item.getProduct();

                if (p.getStockQuantity() < item.getQuantity()) {
                    outOfStock = true;
                    break;
                }
            }

            if (outOfStock) {

                log.warn("Auto disabling MysteryBox {} due to product stock", box.getId());

                box.setIsActive(false);

                mysteryBoxRepository.save(box);
            }
        }
    }
}