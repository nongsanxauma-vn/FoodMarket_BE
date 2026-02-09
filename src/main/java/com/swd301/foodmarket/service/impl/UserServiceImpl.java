package com.swd301.foodmarket.service.impl;

import com.swd301.foodmarket.entity.Role;
import com.swd301.foodmarket.entity.ShipperProfile;
import com.swd301.foodmarket.entity.ShopProfile;
import com.swd301.foodmarket.enums.RoleName;
import com.swd301.foodmarket.enums.UserStatus;
import com.swd301.foodmarket.repository.ShipperProfileRepository;
import com.swd301.foodmarket.repository.ShopProfileRepository;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.swd301.foodmarket.dto.request.UserCreationRequest;
import com.swd301.foodmarket.dto.request.UserUpdateRequest;
import com.swd301.foodmarket.dto.response.UserResponse;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.mapper.UserMapper;
import com.swd301.foodmarket.repository.RoleRepository;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.service.UserService;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserServiceImpl implements UserService {

    UserRepository userRepository;
    RoleRepository roleRepository;
    UserMapper userMapper;
    PasswordEncoder passwordEncoder;
    ShopProfileRepository shopProfileRepository;
    ShipperProfileRepository shipperProfileRepository;

    @Override
    @Transactional
    public UserResponse createUser(UserCreationRequest request) {

        log.info("Create user with email={}, role={}", request.getEmail(), request.getRole());

        // 1. check email tồn tại
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }

        // 2. map basic user
        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setStatus(UserStatus.ACTIVE);

        // 3. xác định role (nếu null -> BUYER)
        RoleName roleName = request.getRole() != null
                ? request.getRole()
                : RoleName.BUYER;

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new AppException(ErrorCode.ROLE_NOT_FOUND));

        user.setRole(role);

        // 4. save user trước
        User savedUser = userRepository.save(user);

        // 5. tạo profile theo role
        switch (roleName) {

            case SHOP_OWNER -> {
                ShopProfile shopProfile = ShopProfile.builder()
                        .owner(savedUser)
                        .shopName("TEMP_SHOP")
                        .address("TEMP_ADDRESS")
                        .ratingAverage(0)
                        .build();
            }

            case SHIPPER -> {
                ShipperProfile shipperProfile = ShipperProfile.builder()
                        .user(savedUser)
                        .status(UserStatus.ACTIVE)
                        .build();
                shipperProfileRepository.save(shipperProfile);
            }

            // BUYER / ADMIN → không cần profile riêng
            default -> {}
        }

        return userMapper.toUserResponse(savedUser);
    }



    @Override
    public UserResponse updateUser(Integer userId, UserUpdateRequest request) {
        log.info("Update user id={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        userMapper.updateUser(user, request);

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return userMapper.toUserResponse(userRepository.save(user));
    }

    @Override
    public UserResponse getUserById(Integer userId) {
        log.info("Get user by id={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        return userMapper.toUserResponse(user);
    }

    @Override
    public List<UserResponse> getAllUsers() {
        log.info("Get all users");

        return userRepository.findAll()
                .stream()
                .map(userMapper::toUserResponse)
                .toList();
    }

    @Override
    public void deleteUser(Integer userId) {
        log.info("Delete user id={}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        userRepository.delete(user);
    }
}


