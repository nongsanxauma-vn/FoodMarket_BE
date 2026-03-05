package com.swd301.foodmarket.service.impl;

import com.swd301.foodmarket.dto.request.BuildPlanCreateRequest;
import com.swd301.foodmarket.dto.request.BuildPlanItemCreateRequest;
import com.swd301.foodmarket.dto.response.BuildPlanResponse;
import com.swd301.foodmarket.entity.BuildPlan;
import com.swd301.foodmarket.entity.BuildPlanItem;
import com.swd301.foodmarket.entity.Product;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.mapper.BuildPlanItemMapper;
import com.swd301.foodmarket.mapper.BuildPlanMapper;
import com.swd301.foodmarket.repository.BuildPlanItemRepository;
import com.swd301.foodmarket.repository.BuildPlanRepository;
import com.swd301.foodmarket.repository.ProductRepository;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.service.BuildPlanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BuildPlanServiceImpl implements BuildPlanService {

    private final BuildPlanRepository buildPlanRepository;
    private final BuildPlanItemRepository buildPlanItemRepository;
    private final BuildPlanMapper buildPlanMapper;
    private final BuildPlanItemMapper buildPlanItemMapper;
    private final UserRepository userRepository;
    private final ProductRepository productRepository; // thêm

    @Override
    public BuildPlanResponse createPlan(BuildPlanCreateRequest request) {

        User buyer = getCurrentUser();

        BuildPlan plan = buildPlanMapper.toEntity(request);
        plan.setBuyer(buyer);

        return buildPlanMapper.toResponse(buildPlanRepository.save(plan));
    }

    @Override
    public BuildPlanResponse getPlan(Integer planId) {

        log.info("Request getPlan with planId = {}", planId);

        BuildPlan plan = buildPlanRepository.findById(planId)
                .orElseThrow(() -> new AppException(ErrorCode.BUILD_PLAN_NOT_FOUND));

        log.info("Plan found: id = {}, name = {}", plan.getId(), plan.getPlanName());

        if (plan.getItems() != null) {
            plan.getItems().forEach(item -> {
                log.info(
                        "Item id = {}, meal = {}, buildPlanId = {}",
                        item.getId(),
                        item.getMealName(),
                        item.getBuildPlan() != null ? item.getBuildPlan().getId() : null
                );
            });
        }

        return buildPlanMapper.toResponse(plan);
    }

    @Override
    public List<BuildPlanResponse> getPlansByBuyer(Integer buyerId) {

        return buildPlanRepository.findByBuyer_Id(buyerId)
                .stream()
                .map(buildPlanMapper::toResponse)
                .toList();
    }

    @Override
    public void addMeal(Integer planId, BuildPlanItemCreateRequest request) {

        BuildPlan plan = buildPlanRepository.findById(planId)
                .orElseThrow(() -> new AppException(ErrorCode.BUILD_PLAN_NOT_FOUND));

        if (!plan.getBuyer().getId().equals(getCurrentUser().getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        BuildPlanItem item = buildPlanItemMapper.toEntity(request);
        item.setBuildPlan(plan);
        item.setCompleted(false);

        // Lấy product từ DB
        Set<Product> products = request.getProductIds().stream()
                .map(id -> productRepository.findById(id)
                        .orElseThrow(() -> new AppException(ErrorCode.PRODUCT_NOT_FOUND)))
                .collect(Collectors.toSet());

        item.setProducts(products);

        buildPlanItemRepository.save(item);
    }

    @Override
    public void markMealCompleted(Integer mealId) {

        BuildPlanItem item = buildPlanItemRepository.findById(mealId)
                .orElseThrow(() -> new AppException(ErrorCode.BUILD_PLAN_ITEM_NOT_FOUND));

        if (!item.getBuildPlan().getBuyer().getId().equals(getCurrentUser().getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        item.setCompleted(true);

        buildPlanItemRepository.save(item);
    }

    private User getCurrentUser() {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        String email = auth.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }

    @Override
    public void deletePlan(Integer planId) {

        BuildPlan plan = buildPlanRepository.findById(planId)
                .orElseThrow(() -> new AppException(ErrorCode.BUILD_PLAN_NOT_FOUND));

        if (!plan.getBuyer().getId().equals(getCurrentUser().getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        buildPlanRepository.delete(plan);
    }

    @Override
    public void deleteMeal(Integer mealId) {

        BuildPlanItem item = buildPlanItemRepository.findById(mealId)
                .orElseThrow(() -> new AppException(ErrorCode.BUILD_PLAN_ITEM_NOT_FOUND));

        if (!item.getBuildPlan().getBuyer().getId().equals(getCurrentUser().getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        buildPlanItemRepository.delete(item);
    }
}