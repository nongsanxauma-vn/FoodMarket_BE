package com.swd301.foodmarket.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.swd301.foodmarket.entity.User;

import com.swd301.foodmarket.enums.RoleName;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByEmail(String email);
    List<User> findByRole_NameIn(List<RoleName> roleNames);
}
