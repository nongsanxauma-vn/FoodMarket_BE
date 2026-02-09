package com.swd301.foodmarket.controller;

import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import com.swd301.foodmarket.dto.request.UserCreationRequest;
import com.swd301.foodmarket.dto.request.UserUpdateRequest;
import com.swd301.foodmarket.dto.response.ApiResponse;
import com.swd301.foodmarket.dto.response.UserResponse;
import com.swd301.foodmarket.service.UserService;

import java.util.List;
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserController {

    UserService userService;

    /**
     * Public – Register user
     * role = null → default BUYER
     * role = SHOP / SHIPPER → tạo profile tương ứng
     */
    @PostMapping("/register")
    public ApiResponse<UserResponse> register(
            @RequestBody @Valid UserCreationRequest request
    ) {
        log.info("Register user email={}, role={}", request.getEmail(), request.getRole());

        return ApiResponse.<UserResponse>builder()
                .result(userService.createUser(request))
                .build();
    }

    /**
     * Admin – Get all users
     */
    @GetMapping
    public ApiResponse<List<UserResponse>> getAllUsers() {
        log.info("Get all users");

        return ApiResponse.<List<UserResponse>>builder()
                .result(userService.getAllUsers())
                .build();
    }

    /**
     * Admin / User – Get user by id
     */
    @GetMapping("/{id}")
    public ApiResponse<UserResponse> getUserById(
            @PathVariable Integer id
    ) {
        log.info("Get user by id={}", id);

        return ApiResponse.<UserResponse>builder()
                .result(userService.getUserById(id))
                .build();
    }

    /**
     * User – Update own account
     * Admin – Update any user
     */
    @PutMapping("/{id}")
    public ApiResponse<UserResponse> updateUser(
            @PathVariable Integer id,
            @RequestBody @Valid UserUpdateRequest request
    ) {
        log.info("Update user id={}", id);

        return ApiResponse.<UserResponse>builder()
                .result(userService.updateUser(id, request))
                .build();
    }

    /**
     * Admin – Delete user
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(
            @PathVariable Integer id
    ) {
        log.info("Delete user id={}", id);

        userService.deleteUser(id);

        return ApiResponse.<Void>builder()
                .message("USER_DELETED")
                .build();
    }
}
