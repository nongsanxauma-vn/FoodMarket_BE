package com.swd301.foodmarket.repository;

import com.swd301.foodmarket.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order,Integer>
{
}
