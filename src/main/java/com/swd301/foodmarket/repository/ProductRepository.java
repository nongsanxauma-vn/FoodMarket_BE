package com.swd301.foodmarket.repository;

import com.swd301.foodmarket.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
