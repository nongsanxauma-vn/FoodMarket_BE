package com.swd301.foodmarket.repository;

import com.swd301.foodmarket.entity.MysteryBox;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// repository/MysteryBoxRepository.java
public interface MysteryBoxRepository extends JpaRepository<MysteryBox, Integer> {
    List<MysteryBox> findByShopOwner_Id(Integer shopOwnerId);
}
