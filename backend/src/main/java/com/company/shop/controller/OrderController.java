package com.company.shop.controller;

import com.company.shop.common.ApiResponse;
import com.company.shop.common.Sessions;
import com.company.shop.domain.Order;
import com.company.shop.domain.OrderRequest;
import com.company.shop.domain.ReturnRequest;
import com.company.shop.service.OrderService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ApiResponse<Order> create(@RequestBody OrderRequest req, HttpSession s) {
        return ApiResponse.ok(orderService.create(Sessions.require(s).getMemberId(), req));
    }

    @GetMapping
    public ApiResponse<List<Order>> list(@RequestParam(required = false) String status,
                                         @RequestParam(required = false) String from,
                                         @RequestParam(required = false) String to, HttpSession s) {
        return ApiResponse.ok(orderService.list(Sessions.require(s).getMemberId(), status, from, to));
    }

    @GetMapping("/summary")
    public ApiResponse<Map<String, Object>> summary(HttpSession s) {
        return ApiResponse.ok(orderService.summary(Sessions.require(s).getMemberId()));
    }

    @GetMapping("/{orderNo}")
    public ApiResponse<Order> detail(@PathVariable String orderNo, HttpSession s) {
        return ApiResponse.ok(orderService.detail(Sessions.require(s).getMemberId(), orderNo));
    }

    /** 주문취소: 입금전이면 바로 [입금전취소], 배송준비중이면 [취소처리중](관리자 환불 대기) */
    @PostMapping("/{orderNo}/cancel")
    public ApiResponse<Void> cancel(@PathVariable String orderNo, HttpSession s) {
        String st = orderService.cancel(Sessions.require(s).getMemberId(), orderNo);
        return ApiResponse.done(OrderService.CANCEL_REQUESTED.equals(st)
                ? "취소 신청이 접수되었습니다. 관리자가 환불계좌로 환불한 뒤 주문취소로 바뀝니다."
                : "주문이 취소되었습니다.");
    }

    /** 구매확정 (이후 반품 불가) */
    @PostMapping("/{orderNo}/confirm")
    public ApiResponse<Void> confirm(@PathVariable String orderNo, HttpSession s) {
        orderService.confirmPurchase(Sessions.require(s).getMemberId(), orderNo);
        return ApiResponse.done("구매확정되었습니다.");
    }

    /** 반품신청 (반품 팝업 / 반품 배송비 결제 페이지) */
    @PostMapping("/{orderNo}/return")
    public ApiResponse<Void> requestReturn(@PathVariable String orderNo, @RequestBody ReturnRequest req, HttpSession s) {
        orderService.requestReturn(Sessions.require(s).getMemberId(), orderNo, req);
        return ApiResponse.done("반품이 접수되었습니다.");
    }

}