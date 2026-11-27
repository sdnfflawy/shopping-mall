package com.company.shop.controller;

import com.company.shop.common.ApiResponse;
import com.company.shop.common.PageResult;
import com.company.shop.domain.Product;
import com.company.shop.domain.Review;
import com.company.shop.service.ProductService;
import com.company.shop.service.ReviewService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    private final ProductService productService;
    private final ReviewService reviewService;

    public ProductController(ProductService productService, ReviewService reviewService) {
        this.productService = productService;
        this.reviewService = reviewService;
    }

    @GetMapping
    public ApiResponse<PageResult<Product>> list(@RequestParam(required = false) String sort,
                                                 @RequestParam(required = false) Integer page,
                                                 @RequestParam(required = false) Integer size) {
        return ApiResponse.ok(productService.list(sort, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<Product> get(@PathVariable Long id) {
        return ApiResponse.ok(productService.get(id));
    }

    @GetMapping("/{id}/reviews")
    public ApiResponse<List<Review>> reviews(@PathVariable Long id, @RequestParam(required = false) Integer limit) {
        return ApiResponse.ok(reviewService.byProduct(id, limit));
    }

}