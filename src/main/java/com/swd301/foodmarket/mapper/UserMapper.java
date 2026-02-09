package com.swd301.foodmarket.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.swd301.foodmarket.dto.request.UserCreationRequest;
import com.swd301.foodmarket.dto.request.UserUpdateRequest;
import com.swd301.foodmarket.dto.response.UserResponse;
import com.swd301.foodmarket.entity.User;
@Mapper(componentModel = "spring")
public interface UserMapper {

    // CREATE
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "status", ignore = true)
    User toUser(UserCreationRequest request);

    // RESPONSE
    @Mapping(
            target = "role",
            expression = "java(user.getRole().getName().name())"
    )
    UserResponse toUserResponse(User user);

    // UPDATE
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "status", ignore = true)
    void updateUser(@MappingTarget User user, UserUpdateRequest request);
}

