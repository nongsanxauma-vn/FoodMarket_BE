package com.swd301.foodmarket.repository;

import com.swd301.foodmarket.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    Optional<Payment> findByPayosOrderCode(String payosOrderCode);

}