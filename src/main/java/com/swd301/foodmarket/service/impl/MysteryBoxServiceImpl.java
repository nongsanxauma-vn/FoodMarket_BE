package com.swd301.foodmarket.service.impl;


import com.swd301.foodmarket.dto.request.MysteryBoxCreationRequest;
import com.swd301.foodmarket.dto.request.MysteryBoxUpdateRequest;
import com.swd301.foodmarket.dto.response.MysteryBoxResponse;
import com.swd301.foodmarket.entity.MysteryBox;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.mapper.MysteryBoxMapper;
import com.swd301.foodmarket.repository.MysteryBoxRepository;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.service.CloudinaryService;
import com.swd301.foodmarket.service.MysteryBoxService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MysteryBoxServiceImpl implements MysteryBoxService {

    private final MysteryBoxRepository mysteryBoxRepository;
    private final MysteryBoxMapper mysteryBoxMapper;
    private final CloudinaryService cloudinaryService;
    private final UserRepository userRepository;

    @Override
    public MysteryBoxResponse createMysteryBox(MysteryBoxCreationRequest request, MultipartFile image) {

        User shopOwner = getCurrentUser();

        MysteryBox box = mysteryBoxMapper.toEntity(request);
        box.setShopOwner(shopOwner);

        if (image != null && !image.isEmpty()) {
            String imageUrl = cloudinaryService.uploadImage(image);
            box.setImageUrl(imageUrl);
        }

        return mysteryBoxMapper.toResponse(mysteryBoxRepository.save(box));
    }

    @Override
    public MysteryBoxResponse updateMysteryBox(Integer id, MysteryBoxUpdateRequest request, MultipartFile image) {

        MysteryBox box = mysteryBoxRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.MYSTERY_BOX_NOT_FOUND));

        if (!box.getShopOwner().getId().equals(getCurrentUser().getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        mysteryBoxMapper.update(box, request);

        if (image != null && !image.isEmpty()) {
            String imageUrl = cloudinaryService.uploadImage(image);
            box.setImageUrl(imageUrl);
        }

        return mysteryBoxMapper.toResponse(mysteryBoxRepository.save(box));
    }

    @Override
    public void deleteMysteryBox(Integer id) {
        MysteryBox box = mysteryBoxRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.MYSTERY_BOX_NOT_FOUND));

        mysteryBoxRepository.delete(box);
    }

    @Override
    public MysteryBoxResponse getById(Integer id) {
        return mysteryBoxMapper.toResponse(
                mysteryBoxRepository.findById(id)
                        .orElseThrow(() -> new AppException(ErrorCode.MYSTERY_BOX_NOT_FOUND))
        );
    }

    @Override
    public List<MysteryBoxResponse> getMyMysteryBoxes() {
        User user = getCurrentUser();
        return mysteryBoxRepository.findByShopOwner_Id(user.getId())
                .stream()
                .map(mysteryBoxMapper::toResponse)
                .toList();
    }

    @Override
    public List<MysteryBoxResponse> getAll() {
        return mysteryBoxRepository.findAll()
                .stream()
                .map(mysteryBoxMapper::toResponse)
                .toList();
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
}