package com.agrisync.controller;

import com.agrisync.dto.request.DomainRequests.CreateReviewRequest;
import com.agrisync.dto.response.ApiResponse;
import com.agrisync.dto.response.DomainResponses.ReviewResponse;
import com.agrisync.security.CurrentUser;
import com.agrisync.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReviewResponse>> create(@Valid @RequestBody CreateReviewRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Review submitted.", reviewService.create(CurrentUser.id(), req)));
    }

    @GetMapping("/received")
    public ApiResponse<List<ReviewResponse>> received() {
        return ApiResponse.ok(reviewService.listReceived(CurrentUser.id()));
    }

    @GetMapping("/machinery/{id}")
    public ApiResponse<List<ReviewResponse>> forMachinery(@PathVariable Long id) {
        return ApiResponse.ok(reviewService.listForMachinery(id));
    }
}
