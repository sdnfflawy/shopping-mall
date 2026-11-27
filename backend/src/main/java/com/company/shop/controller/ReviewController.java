package com.company.shop.controller;

import com.company.shop.common.ApiResponse;
import com.company.shop.common.PageResult;
import com.company.shop.common.Sessions;
import com.company.shop.domain.Review;
import com.company.shop.domain.ReviewRequest;
import com.company.shop.service.ReviewService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public ApiResponse<PageResult<Review>> board(@RequestParam(required = false) Integer page,
                                                 @RequestParam(required = false) Integer size) {
        return ApiResponse.ok(reviewService.board(page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<Review> get(@PathVariable Long id) {
        return ApiResponse.ok(reviewService.get(id));
    }

    @PostMapping
    public ApiResponse<Review> create(@RequestBody ReviewRequest req, HttpSession s) {
        return ApiResponse.ok(reviewService.create(Sessions.require(s).getMemberId(), req));
    }

}