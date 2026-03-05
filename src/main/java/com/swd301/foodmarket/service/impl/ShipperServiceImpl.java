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
import com.swd301.foodmarket.enums.OrderStatus;
import com.swd301.foodmarket.enums.RoleName;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.repository.OrderRepository;
import com.swd301.foodmarket.repository.ShipperLocationRepository;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.service.GoongMapService;
import com.swd301.foodmarket.service.ShipperService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    GoongMapService goongMapService; // ✅ Inject Goong service

    // ===================== HELPER =====================

    private User getCurrentShipper() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
        if (user.getRole().getName() != RoleName.SHIPPER) {
            throw new AppException(ErrorCode.MISS_ROLE);
        }
        return user;
    }

    /**
     * Lấy lat/lng của order.shippingAddress
     * Ưu tiên lấy từ cache trong DB, nếu chưa có thì gọi Goong geocode rồi cache lại
     */
    private LatLong getOrGeocodeOrderLocation(Order order) {
        // Cache hit: đã có lat/lng từ trước
        if (order.getShippingLatitude() != null && order.getShippingLongitude() != null) {
            return new LatLong(order.getShippingLatitude(), order.getShippingLongitude());
        }

        // Cache miss: gọi Goong geocode
        log.info("[Goong] Cache miss cho order {}, geocoding '{}'", order.getId(), order.getShippingAddress());
        LatLong latLong = goongMapService.geocodeAddress(order.getShippingAddress());

        if (latLong != null) {
            // Lưu lại vào DB để lần sau không gọi API nữa (tiết kiệm quota)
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

    // ===================== REST METHODS =====================

    /**
     * Lấy top 6 đơn gần shipper nhất (dựa vào GPS shipper + Goong Distance Matrix)
     *
     * Flow:
     * 1. Lấy tất cả đơn CONFIRMED chưa có shipper
     * 2. Với mỗi đơn: geocode shippingAddress (có cache) → tính distance với shipper
     * 3. Sort theo distance → lấy top 6
     */
    @Override
    @Transactional
    public List<AvailableOrderResponse> getAvailableOrdersNearby(Double shipperLat, Double shipperLng) {
        getCurrentShipper(); // validate role

        LatLong shipperLocation = new LatLong(shipperLat, shipperLng);

        List<Order> availableOrders = orderRepository.findByShipperIsNullAndStatus(OrderStatus.CONFIRMED);
        // ===== DEBUG LOG =====
        log.info("[DEBUG] Total CONFIRMED orders without shipper: {}", availableOrders.size());
        availableOrders.forEach(o ->
                log.info("[DEBUG] Order id={}, address='{}', lat={}, lng={}",
                        o.getId(), o.getShippingAddress(), o.getShippingLatitude(), o.getShippingLongitude())
        );
        return availableOrders.stream()
                .map(order -> {
                    // Lấy/geocode toạ độ đơn hàng
                    LatLong orderLocation = getOrGeocodeOrderLocation(order);

                    Double distanceKm = null;
                    if (orderLocation != null) {
                        // Gọi Goong Distance Matrix để tính khoảng cách thực tế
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
                            .distanceKm(distanceKm) // ✅ khoảng cách thực tế từ Goong
                            .build();
                })
                // Sort theo khoảng cách, đơn không tính được distance xuống cuối
                .sorted(Comparator.comparingDouble(o ->
                        o.getDistanceKm() != null ? o.getDistanceKm() : Double.MAX_VALUE))
                .limit(6) // top 6 gần nhất
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ShipperOrderResponse acceptOrder(Integer orderId) {
        User shipper = getCurrentShipper();

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (order.getShipper() != null) {
            throw new AppException(ErrorCode.ORDER_ALREADY_TAKEN);
        }
        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new AppException(ErrorCode.INVALID_ORDER_STATUS);
        }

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
        order.setStatus(request.getStatus());

        if (request.getNote() != null && !request.getNote().isBlank()) {
            order.setNote(request.getNote());
        }

        // Giao xong/thất bại → giải phóng shipper location khỏi đơn này
        if (request.getStatus() == OrderStatus.DELIVERED || request.getStatus() == OrderStatus.FAILED) {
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
        return orderRepository.findByShipper(shipper)
                .stream()
                .map(this::toShipperOrderResponse)
                .collect(Collectors.toList());
    }

    // ===================== WEBSOCKET =====================

    @Override
    @Transactional
    public ShipperLocationResponse updateLocation(ShipperLocationRequest request) {
        User shipper = getCurrentShipper();

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        // Upsert vị trí shipper
        ShipperLocation location = shipperLocationRepository.findByShipper(shipper)
                .orElse(ShipperLocation.builder().shipper(shipper).build());

        location.setLatitude(request.getLatitude());
        location.setLongitude(request.getLongitude());
        location.setCurrentOrder(order);
        shipperLocationRepository.save(location);

        return ShipperLocationResponse.builder()
                .shipperId(shipper.getId())
                .shipperName(shipper.getFullName())
                .orderId(order.getId())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .updatedAt(location.getUpdatedAt())
                .build();
    }

    @Override
    public ShipperLocationResponse getShipperLocationByOrder(Integer orderId) {
        ShipperLocation location = shipperLocationRepository.findByCurrentOrder_Id(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.LOCATION_NOT_FOUND));

        return ShipperLocationResponse.builder()
                .shipperId(location.getShipper().getId())
                .shipperName(location.getShipper().getFullName())
                .orderId(orderId)
                .latitude(location.getLatitude())
                .longitude(location.getLongitude())
                .updatedAt(location.getUpdatedAt())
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