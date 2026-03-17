package com.swd301.foodmarket.repository;

import com.swd301.foodmarket.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
    List<Review> findByShopOwnerId(Integer shopOwnerId);

    boolean existsByOrderDetailId(Integer orderDetailId);

    boolean existsByMysteryBoxId(Integer mysteryBoxId);
}
