package com.swd301.foodmarket.mapper;

import com.swd301.foodmarket.dto.request.BuildPlanCreateRequest;
import com.swd301.foodmarket.dto.response.BuildPlanResponse;
import com.swd301.foodmarket.entity.BuildPlan;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = BuildPlanItemMapper.class)
public interface BuildPlanMapper {

    BuildPlan toEntity(BuildPlanCreateRequest request);

    @Mapping(target = "buyerId", source = "buyer.id")
    BuildPlanResponse toResponse(BuildPlan plan);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "buyer", ignore = true)
    @Mapping(target = "items", ignore = true)
    @Mapping(target = "products", ignore = true)
    void update(@MappingTarget BuildPlan plan, BuildPlanCreateRequest request);
}