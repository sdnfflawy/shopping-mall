package com.company.shop.controller;

import com.company.shop.common.ApiResponse;
import com.company.shop.common.Sessions;
import com.company.shop.domain.CartItem;
import com.company.shop.domain.CartRequest;
import com.company.shop.service.CartService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ApiResponse<List<CartItem>> list(HttpSession s) {
        return ApiResponse.ok(cartService.list(Sessions.require(s).getMemberId()));
    }

    @PostMapping
    public ApiResponse<Void> add(@RequestBody CartRequest req, HttpSession s) {
        cartService.add(Sessions.require(s).getMemberId(), req.getProductId(), req.getQty());
        return ApiResponse.done("장바구니에 담았습니다.");
    }

    @PutMapping("/{productId}")
    public ApiResponse<Void> setQty(@PathVariable Long productId, @RequestBody CartRequest req, HttpSession s) {
        cartService.setQty(Sessions.require(s).getMemberId(), productId, req.getQty());
        return ApiResponse.done("수정되었습니다.");
    }

    @DeleteMapping("/{productId}")
    public ApiResponse<Void> remove(@PathVariable Long productId, HttpSession s) {
        cartService.remove(Sessions.require(s).getMemberId(), productId);
        return ApiResponse.done("삭제되었습니다.");
    }

}