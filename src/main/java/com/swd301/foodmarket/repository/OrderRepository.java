package com.swd301.foodmarket.repository;

import com.swd301.foodmarket.entity.Order;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order,Integer>
{
    // Danh sách đơn chờ shipper nhận (chưa có shipper, status = CONFIRMED)
    List<Order> findByShipperIsNullAndStatus(OrderStatus status);

    // Đơn của shipper này
    List<Order> findByShipper(User shipper);
    List<Order> findByBuyerId(Integer buyerId);

    long countByBuyerIdAndStatus(Integer buyerId, OrderStatus status);

    // Đơn của shipper theo trạng thái
    List<Order> findByShipperAndStatus(User shipper, OrderStatus status);
}
