package com.swd301.foodmarket.controller;

import com.swd301.foodmarket.dto.request.BuildPlanCreateRequest;
import com.swd301.foodmarket.dto.request.BuildPlanItemCreateRequest;
import com.swd301.foodmarket.dto.response.ApiResponse;
import com.swd301.foodmarket.dto.response.BuildPlanResponse;
import com.swd301.foodmarket.service.BuildPlanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/build-plans")
@RequiredArgsConstructor
public class BuildPlanController {

    private final BuildPlanService buildPlanService;

    // Create new plan
    @PostMapping
    public ApiResponse<BuildPlanResponse> createPlan(
            @Valid @RequestBody BuildPlanCreateRequest request
    ) {
        return ApiResponse.<BuildPlanResponse>builder()
                .result(buildPlanService.createPlan(request))
                .build();
    }

    // Get plan by id
    @GetMapping("/{id}")
    public ApiResponse<BuildPlanResponse> getPlan(
            @PathVariable Integer id
    ) {
        return ApiResponse.<BuildPlanResponse>builder()
                .result(buildPlanService.getPlan(id))
                .build();
    }

    // Get plans by buyer
    @GetMapping("/buyer/{buyerId}")
    public ApiResponse<List<BuildPlanResponse>> getPlansByBuyer(
            @PathVariable Integer buyerId
    ) {
        return ApiResponse.<List<BuildPlanResponse>>builder()
                .result(buildPlanService.getPlansByBuyer(buyerId))
                .build();
    }

    // Add meal to plan
    @PostMapping("/{planId}/meals")
    public ApiResponse<Void> addMeal(
            @PathVariable Integer planId,
            @Valid @RequestBody BuildPlanItemCreateRequest request
    ) {
        buildPlanService.addMeal(planId, request);
        return ApiResponse.<Void>builder().build();
    }

    // Mark meal completed
    @PutMapping("/meals/{mealId}/complete")
    public ApiResponse<Void> markMealCompleted(
            @PathVariable Integer mealId
    ) {
        buildPlanService.markMealCompleted(mealId);
        return ApiResponse.<Void>builder().build();
    }

    // Delete plan
    @DeleteMapping("/{planId}")
    public ApiResponse<Void> deletePlan(
            @PathVariable Integer planId
    ) {
        buildPlanService.deletePlan(planId);
        return ApiResponse.<Void>builder().build();
    }

    // Delete meal
    @DeleteMapping("/meals/{mealId}")
    public ApiResponse<Void> deleteMeal(
            @PathVariable Integer mealId
    ) {
        buildPlanService.deleteMeal(mealId);
        return ApiResponse.<Void>builder().build();
    }
}