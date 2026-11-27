package com.company.shop.controller;

import com.company.shop.common.ApiResponse;
import com.company.shop.common.Valid;
import com.company.shop.service.BannerService;
import com.company.shop.service.OrderService;
import com.company.shop.service.ProductService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class MainController {
    private final ProductService productService;
    private final OrderService orderService;
    private final BannerService bannerService;

    @Value("${shop.cashback-url:}")
    private String cashbackUrl;

    public MainController(ProductService productService, OrderService orderService, BannerService bannerService) {
        this.productService = productService;
        this.orderService = orderService;
        this.bannerService = bannerService;
    }

    @GetMapping("/main")
    public ApiResponse<Map<String, Object>> main() {
        Map<String, Object> r = productService.main();
        r.put("banners", bannerService.publicList());          // 관리자가 올린 배너 이미지
        r.put("bannerSeconds", bannerService.seconds());       // 자동 전환 간격(초)
        return ApiResponse.ok(r);
    }

    /** 화면에서 필요한 설정값(입금계좌 목록, 배송비, 반품배송비, 환불은행 목록, 광고캐시백 주소) */
    @GetMapping("/config")
    public ApiResponse<Map<String, Object>> config() {
        Map<String, Object> r = new LinkedHashMap<String, Object>();
        r.put("bankAccounts", orderService.bankAccounts());
        r.put("shippingFee", orderService.getShippingFee());
        r.put("returnShippingFee", orderService.getReturnShippingFee());   // 단순변심 반품 배송비
        r.put("refundBanks", Valid.REFUND_BANKS);                          // 환불계좌 은행 목록
        r.put("returnDays", orderService.getReturnDays());                 // 반품 가능 기간(배송완료 후 일)
        r.put("depositDays", orderService.getDepositDays());               // 입금 기한(주문 후 일)
        r.put("cashbackUrl", cashbackUrl);
        return ApiResponse.ok(r);
    }
}
  