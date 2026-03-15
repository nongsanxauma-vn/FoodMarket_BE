package com.swd301.foodmarket.service.impl;

import com.swd301.foodmarket.dto.goong.LatLong;
import com.swd301.foodmarket.dto.request.ShipperLocationRequest;
import com.swd301.foodmarket.dto.request.UpdateOrderStatusRequest;
import com.swd301.foodmarket.dto.response.AvailableOrderResponse;
import com.swd301.foodmarket.dto.response.ShipperLocationResponse;
import com.swd301.foodmarket.dto.response.ShipperOrderResponse;
import com.swd301.foodmarket.entity.Order;
import com.swd301.foodmarket.entity.ShipperLocation;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.entity.Wallet;
import com.swd301.foodmarket.enums.OrderStatus;
import com.swd301.foodmarket.enums.RoleName;
import com.swd301.foodmarket.enums.WalletType;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.repository.OrderRepository;
import com.swd301.foodmarket.repository.ShipperLocationRepository;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.repository.WalletRepository;
import com.swd301.foodmarket.service.GoongMapService;
import com.swd301.foodmarket.service.ShipperService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ShipperServiceImpl implements ShipperService {

    OrderRepository orderRepository;
    ShipperLocationRepository shipperLocationRepository;
    UserRepository userRepository;
    GoongMapService goongMapService;
    WalletRepository walletRepository;
    // ===================== HELPERS =====================

    private User getCurrentShipper() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return getShipperByEmail(email);
    }

    // ✅ Helper dùng cho WebSocket (không cần SecurityContext)
    private User getShipperByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        if (user.getRole().getName() != RoleName.SHIPPER) {
            throw new AppException(ErrorCode.MISS_ROLE);
        }
        return user;
    }

    private LatLong getOrGeocodeOrderLocation(Order order) {
        if (order.getShippingLatitude() != null && order.getShippingLongitude() != null) {
            return new LatLong(order.getShippingLatitude(), order.getShippingLongitude());
        }
        log.info("[Goong] Cache miss cho order {}, geocoding '{}'", order.getId(), order.getShippingAddress());
        LatLong latLong = goongMapService.geocodeAddress(order.getShippingAddress());
        if (latLong != null) {
            order.setShippingLatitude(latLong.getLatitude());
            order.setShippingLongitude(latLong.getLongitude());
            orderRepository.save(order);
        }
        return latLong;
    }

    private ShipperOrderResponse toShipperOrderResponse(Order order) {
        return ShipperOrderResponse.builder()
                .orderId(order.getId())
                .buyerName(order.getBuyer().getFullName())
                .buyerPhone(order.getBuyer().getPhoneNumber())
                .shippingAddress(order.getShippingAddress())
                .recipientName(order.getRecipientName())
                .recipientPhone(order.getRecipientPhone())
                .shippingFee(order.getShippingFee())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .estimatedDeliveryDate(order.getEstimatedDeliveryDate())
                .note(order.getNote())
                .build();
    }

    // ===================== REST =====================

    @Override
    @Transactional
    public List<AvailableOrderResponse> getAvailableOrdersNearby(Double shipperLat, Double shipperLng) {
        getCurrentShipper();
        LatLong shipperLocation = new LatLong(shipperLat, shipperLng);
        List<Order> availableOrders = orderRepository.findByShipperIsNullAndStatus(OrderStatus.CONFIRMED);
        log.info("[DEBUG] Total CONFIRMED orders without shipper: {}", availableOrders.size());

        return availableOrders.stream()
                .map(order -> {
                    LatLong orderLocation = getOrGeocodeOrderLocation(order);
                    Double distanceKm = null;
                    if (orderLocation != null) {
                        distanceKm = goongMapService.getDistanceKm(shipperLocation, orderLocation);
                        if (distanceKm == Double.MAX_VALUE) distanceKm = null;
                    }
                    return AvailableOrderResponse.builder()
                            .orderId(order.getId())
                            .shopName(order.getShopOwner().getShopName())
                            .shopAddress(order.getShopOwner().getAddress())
                            .shippingAddress(order.getShippingAddress())
                            .recipientName(order.getRecipientName())
                            .recipientPhone(order.getRecipientPhone())
                            .shippingFee(order.getShippingFee())
                            .totalAmount(order.getTotalAmount())
                            .status(order.getStatus())
                            .createdAt(order.getCreatedAt())
                            .estimatedDeliveryDate(order.getEstimatedDeliveryDate())
                            .distanceKm(distanceKm)
                            .build();
                })
                .sorted(Comparator.comparingDouble(o ->
                        o.getDistanceKm() != null ? o.getDistanceKm() : Double.MAX_VALUE))
                .limit(6)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ShipperOrderResponse acceptOrder(Integer orderId) {
        User shipper = getCurrentShipper();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));
        if (order.getShipper() != null) throw new AppException(ErrorCode.ORDER_ALREADY_TAKEN);
        if (order.getStatus() != OrderStatus.CONFIRMED) throw new AppException(ErrorCode.INVALID_ORDER_STATUS);
        order.setShipper(shipper);
        order.setStatus(OrderStatus.SHIPPING);
        orderRepository.save(order);
        log.info("Shipper {} accepted order {}", shipper.getId(), orderId);
        return toShipperOrderResponse(order);
    }

    @Override
    @Transactional
    public ShipperOrderResponse updateOrderStatus(Integer orderId, UpdateOrderStatusRequest request) {

        User shipper = getCurrentShipper();

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (!order.getShipper().getId().equals(shipper.getId())) {
            throw new AppException(ErrorCode.MISS_ROLE);
        }

        validateStatusTransition(order.getStatus(), request.getStatus());

        log.info("[SHIPPER] Update order {} → {}", orderId, request.getStatus());

        order.setStatus(request.getStatus());

        if (request.getNote() != null && !request.getNote().isBlank()) {
            order.setNote(request.getNote());
        }

        // ====================================================
        // TRẢ TIỀN SHIPPER KHI GIAO HÀNG THÀNH CÔNG
        // ====================================================

        if (request.getStatus() == OrderStatus.DELIVERED) {

            BigDecimal shippingFee = order.getShippingFee() != null
                    ? order.getShippingFee()
                    : BigDecimal.ZERO;

            log.info("Processing shipping payout for order {}", orderId);
            log.info("Shipping fee: {}", shippingFee);

            if (shippingFee.compareTo(BigDecimal.ZERO) > 0) {

                Wallet shipperWallet = walletRepository.findByShipperIdForUpdate(shipper.getId())
                        .orElseThrow(() -> new AppException(ErrorCode.WALLET_NOT_FOUND));

                log.info("Shipper wallet BEFORE frozen balance: {}", shipperWallet.getFrozenBalance());

                // cộng tiền ship vào ví shipper
                shipperWallet.setFrozenBalance(
                        shipperWallet.getFrozenBalance().add(shippingFee)
                );

                // tăng tổng doanh thu shipper
                shipperWallet.setTotalRevenueAllTime(
                        shipperWallet.getTotalRevenueAllTime().add(shippingFee)
                );

                shipperWallet.setUpdatedAt(LocalDateTime.now());

                walletRepository.save(shipperWallet);

                log.info("Shipper wallet AFTER frozen balance: {}", shipperWallet.getFrozenBalance());
            }
        }

        // ====================================================
        // CLEAR CURRENT ORDER FROM SHIPPER LOCATION
        // ====================================================

        if (request.getStatus() == OrderStatus.DELIVERED
                || request.getStatus() == OrderStatus.FAILED) {

            shipperLocationRepository.findByShipper(shipper).ifPresent(loc -> {
                loc.setCurrentOrder(null);
                shipperLocationRepository.save(loc);
            });
        }

        orderRepository.save(order);

        log.info("Order {} → {} by shipper {}", orderId, request.getStatus(), shipper.getId());

        return toShipperOrderResponse(order);
    }


    @Override
    public List<ShipperOrderResponse> getMyOrders() {
        User shipper = getCurrentShipper();
        return orderRepository.findByShipper(shipper).stream()
                .map(this::toShipperOrderResponse)
                .collect(Collectors.toList());
    }

    // ===================== WEBSOCKET =====================

    /**
     * Dùng cho WebSocket — nhận email từ Principal thay vì SecurityContext
     */
    @Override
    @Transactional
    public ShipperLocationResponse updateLocationByEmail(String email, ShipperLocationRequest request) {
        // ✅ Không dùng SecurityContextHolder — tránh null trên WebSocket thread
        User shipper = getShipperByEmail(email);

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        ShipperLocation location = shipperLocationRepository.findByShipper(shipper)
                .orElse(ShipperLocation.builder().shipper(shipper).build());

        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());
        location.setCurrentOrder(order);
        shipperLocationRepository.save(location);

        log.info("[WS] Location saved for shipper {} order {}: ({}, {})",
                shipper.getId(), order.getId(), request.getLatitude(), request.getLongitude());

        return ShipperLocationResponse.builder()
                .shipperId(shipper.getId())
                .shipperName(shipper.getFullName())
                .orderId(order.getId())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .updatedAt(location.getUpdatedAt())
                // ✅ Trả về tọa độ điểm đến để FE vẽ đường
                .destLatitude(order.getShippingLatitude())
                .destLongitude(order.getShippingLongitude())
                .build();
    }

    /**
     * Giữ lại để tương thích — dùng SecurityContext (cho REST)
     */
    @Override
    @Transactional
    public ShipperLocationResponse updateLocation(ShipperLocationRequest request) {
        User shipper = getCurrentShipper();
        return updateLocationByEmail(shipper.getEmail(), request);
    }

    @Override
    public ShipperLocationResponse getShipperLocationByOrder(Integer orderId) {
        ShipperLocation location = shipperLocationRepository.findByCurrentOrder_Id(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.LOCATION_NOT_FOUND));

        Order order = location.getCurrentOrder();

        return ShipperLocationResponse.builder()
                .shipperId(location.getShipper().getId())
                .shipperName(location.getShipper().getFullName())
                .orderId(orderId)
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .updatedAt(location.getUpdatedAt())
                // ✅ Tọa độ điểm đến
                .destLatitude(order != null ? order.getShippingLatitude() : null)
                .destLongitude(order != null ? order.getShippingLongitude() : null)
                .build();
    }

    // ===================== PRIVATE =====================

    private void validateStatusTransition(OrderStatus current, OrderStatus next) {
        boolean valid = switch (current) {
            case SHIPPING -> next == OrderStatus.DELIVERED || next == OrderStatus.FAILED;
            default -> false;
        };
        if (!valid) throw new AppException(ErrorCode.INVALID_ORDER_STATUS);
    }
}