package com.swd301.foodmarket.service;

import com.swd301.foodmarket.dto.request.BuildPlanCreateRequest;
import com.swd301.foodmarket.dto.request.BuildPlanItemCreateRequest;
import com.swd301.foodmarket.dto.response.BuildPlanResponse;

import java.util.List;

public interface BuildPlanService {

    BuildPlanResponse createPlan(BuildPlanCreateRequest request);

    BuildPlanResponse getPlan(Integer planId);

    List<BuildPlanResponse> getPlansByBuyer(Integer buyerId);

    void addMeal(Integer planId, BuildPlanItemCreateRequest request);

    void markMealCompleted(Integer mealId);

    void deletePlan(Integer planId);

    void deleteMeal(Integer mealId);
}