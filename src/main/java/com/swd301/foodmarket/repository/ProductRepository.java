package com.swd301.foodmarket.repository;

import com.swd301.foodmarket.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product,Integer> {
    List<Product> findByShopOwnerId(Integer ownerId);
}
