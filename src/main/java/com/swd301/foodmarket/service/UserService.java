package com.swd301.foodmarket.service;

import com.swd301.foodmarket.dto.request.UserCreationRequest;
import com.swd301.foodmarket.dto.request.UserUpdateRequest;
import com.swd301.foodmarket.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserCreationRequest request);

    UserResponse updateUser(Integer userId, UserUpdateRequest request);

    UserResponse getUserById(Integer userId);

    UserResponse getMyInfo();

    UserResponse updateMyInfo(UserUpdateRequest request);

    List<UserResponse> getAllUsers();

    void deleteUser(Integer userId);

    void activateUser(Integer userId);

    void deactivateUser(Integer userId);
}