package com.swd301.foodmarket.service.impl;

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
import com.swd301.foodmarket.service.ShipperService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    private AvailableOrderResponse toAvailableOrderResponse(Order order) {
        return AvailableOrderResponse.builder()
                .orderId(order.getId())
                .shopName(order.getShopOwner().getShopName())
                .shopAddress(order.getShopOwner().getAddress()) // địa chỉ kho/cửa hàng
                .shippingAddress(order.getShippingAddress())
                .recipientName(order.getRecipientName())
                .recipientPhone(order.getRecipientPhone())
                .shippingFee(order.getShippingFee())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .estimatedDeliveryDate(order.getEstimatedDeliveryDate())
                .build();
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

    @Override
    public List<AvailableOrderResponse> getAvailableOrders() {
        // Chỉ lấy đơn status = CONFIRMED, chưa có shipper
        return orderRepository.findByShipperIsNullAndStatus(OrderStatus.CONFIRMED)
                .stream()
                .map(this::toAvailableOrderResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ShipperOrderResponse acceptOrder(Integer orderId) {
        User shipper = getCurrentShipper();

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        // Kiểm tra đơn còn available không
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

        // Chỉ shipper của đơn này mới được cập nhật
        if (!order.getShipper().getId().equals(shipper.getId())) {
            throw new AppException(ErrorCode.MISS_ROLE);
        }

        // Validate luồng trạng thái hợp lệ
        validateStatusTransition(order.getStatus(), request.getStatus());

        order.setStatus(request.getStatus());

        // Nếu có ghi chú (vd: lý do giao thất bại)
        if (request.getNote() != null && !request.getNote().isBlank()) {
            order.setNote(request.getNote());
        }

        // Nếu giao xong hoặc thất bại → xoá vị trí shipper khỏi đơn này
        if (request.getStatus() == OrderStatus.DELIVERED || request.getStatus() == OrderStatus.FAILED) {
            shipperLocationRepository.findByShipper(shipper).ifPresent(loc -> {
                loc.setCurrentOrder(null);
                shipperLocationRepository.save(loc);
            });
        }

        orderRepository.save(order);

        log.info("Order {} status updated to {} by shipper {}", orderId, request.getStatus(), shipper.getId());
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

    // ===================== WEBSOCKET METHOD =====================

    @Override
    @Transactional
    public ShipperLocationResponse updateLocation(ShipperLocationRequest request) {
        User shipper = getCurrentShipper();

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        // Upsert: nếu đã có record thì update, chưa có thì tạo mới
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

    // ===================== PRIVATE HELPER =====================

    /**
     * Kiểm tra chuyển trạng thái hợp lệ:
     * SHIPPING → DELIVERED ✅
     * SHIPPING → FAILED    ✅
     * Các case khác        ❌
     */
    private void validateStatusTransition(OrderStatus current, OrderStatus next) {
        boolean valid = switch (current) {
            case SHIPPING -> next == OrderStatus.DELIVERED || next == OrderStatus.FAILED;
            default -> false;
        };
        if (!valid) {
            throw new AppException(ErrorCode.INVALID_ORDER_STATUS);
        }
    }
}