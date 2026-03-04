package com.swd301.foodmarket.mapper;

import com.swd301.foodmarket.dto.request.MysteryBoxCreationRequest;
import com.swd301.foodmarket.dto.request.MysteryBoxUpdateRequest;
import com.swd301.foodmarket.dto.response.MysteryBoxResponse;
import com.swd301.foodmarket.entity.MysteryBox;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


@Mapper(componentModel = "spring")
public interface MysteryBoxMapper {

    MysteryBox toEntity(MysteryBoxCreationRequest request);

    @Mapping(target = "shopOwnerId", source = "shopOwner.id")
    MysteryBoxResponse toResponse(MysteryBox box);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "shopOwner", ignore = true)
    void update(@MappingTarget MysteryBox box, MysteryBoxUpdateRequest request);
}