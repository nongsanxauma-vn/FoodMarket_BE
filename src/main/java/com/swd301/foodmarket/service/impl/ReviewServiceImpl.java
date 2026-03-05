package com.swd301.foodmarket.service.impl;

import com.swd301.foodmarket.dto.request.ReviewCreateRequest;
import com.swd301.foodmarket.dto.request.ReviewReplyRequest;
import com.swd301.foodmarket.dto.request.ReviewUpdateRequest;
import com.swd301.foodmarket.dto.response.ReviewResponse;
import com.swd301.foodmarket.entity.OrderDetail;
import com.swd301.foodmarket.entity.Review;
import com.swd301.foodmarket.entity.User;
import com.swd301.foodmarket.exception.AppException;
import com.swd301.foodmarket.exception.ErrorCode;
import com.swd301.foodmarket.mapper.ReviewMapper;
import com.swd301.foodmarket.repository.OrderDetailRepository;
import com.swd301.foodmarket.repository.ReviewRepository;
import com.swd301.foodmarket.repository.UserRepository;
import com.swd301.foodmarket.service.CloudinaryService;
import com.swd301.foodmarket.service.ReviewService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReviewServiceImpl implements ReviewService {
    ReviewRepository reviewRepository;
    OrderDetailRepository orderDetailRepository;
    UserRepository userRepository;
    ReviewMapper reviewMapper;
    CloudinaryService cloudinaryService;

    @Override
    public ReviewResponse createReview(ReviewCreateRequest request, MultipartFile evidenceFile) {

        OrderDetail orderDetail = orderDetailRepository.findById(request.getOrderDetailId())
                .orElseThrow(() -> new AppException(ErrorCode.ORDER_NOT_FOUND));

        if (reviewRepository.existsByOrderDetailId(request.getOrderDetailId())) {
            throw new AppException(ErrorCode.REVIEW_ALREADY_EXISTS);
        }

        User buyer = getCurrentUser();
        User shopOwner = orderDetail.getProduct().getShopOwner();

        Review review = reviewMapper.toReview(request);

        review.setBuyer(buyer);
        review.setShopOwner(shopOwner);
        review.setOrderDetail(orderDetail);

        if (evidenceFile != null && !evidenceFile.isEmpty()) {
            String url = cloudinaryService.uploadImage(evidenceFile);
            review.setEvidence(url);
        }

        return reviewMapper.toResponse(reviewRepository.save(review));
    }

    @Override
    public ReviewResponse updateReview(Integer reviewId, ReviewUpdateRequest request, MultipartFile evidenceFile) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        if (!review.getBuyer().getId().equals(getCurrentUser().getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        review.setRatingStar(BigDecimal.valueOf(request.getRatingStar()));
        review.setComment(request.getComment());

        if (evidenceFile != null && !evidenceFile.isEmpty()) {
            String url = cloudinaryService.uploadImage(evidenceFile);
            review.setEvidence(url);
        }

        return reviewMapper.toResponse(reviewRepository.save(review));
    }

    @Override
    public void deleteReview(Integer reviewId) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        if (!review.getBuyer().getId().equals(getCurrentUser().getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        reviewRepository.delete(review);
    }

    @Override
    public ReviewResponse getReviewById(Integer reviewId) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        return reviewMapper.toResponse(review);
    }

    @Override
    public List<ReviewResponse> getAllReviews() {

        return reviewRepository.findAll()
                .stream()
                .map(reviewMapper::toResponse)
                .toList();
    }

    @Override
    public List<ReviewResponse> getReviewsByShop(Integer shopId) {

        return reviewRepository.findByShopOwnerId(shopId)
                .stream()
                .map(reviewMapper::toResponse)
                .toList();
    }


    @Override
    public ReviewResponse replyReview(Integer reviewId, ReviewReplyRequest request) {

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new AppException(ErrorCode.REVIEW_NOT_FOUND));

        if (!review.getShopOwner().getId().equals(getCurrentUser().getId())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        review.setReplyFromShop(request.getReplyFromShop());

        return reviewMapper.toResponse(reviewRepository.save(review));
    }

    private User getCurrentUser() {

        String email = SecurityContextHolder.getContext().getAuthentication().getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));
    }
}
