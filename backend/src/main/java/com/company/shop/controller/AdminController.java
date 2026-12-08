package com.company.shop.controller;

import com.company.shop.common.ApiResponse;
import com.company.shop.common.PageResult;
import com.company.shop.domain.*;
import com.company.shop.service.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** 관리자 전용 API (/api/admin/**) - AuthInterceptor 가 ADMIN 권한을 검사합니다. */
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final DashboardService dashboardService;
    private final OrderService orderService;
    private final ProductService productService;
    private final MemberService memberService;
    private final NoticeService noticeService;
    private final InquiryService inquiryService;
    private final BannerService bannerService;

    public AdminController(DashboardService dashboardService, OrderService orderService, ProductService productService,
                           MemberService memberService, NoticeService noticeService, InquiryService inquiryService,
                           BannerService bannerService) {
        this.bannerService = bannerService;
        this.dashboardService = dashboardService;
        this.orderService = orderService;
        this.productService = productService;
        this.memberService = memberService;
        this.noticeService = noticeService;
        this.inquiryService = inquiryService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.ok(dashboardService.summary());
    }

    // ---------- 주문 ----------
    @GetMapping("/orders")
    public ApiResponse<PageResult<Order>> orders(@RequestParam(required = false) String from,
                                                 @RequestParam(required = false) String to,
                                                 @RequestParam(required = false) String qtype,
                                                 @RequestParam(required = false) String q,
                                                 @RequestParam(required = false) String status,
                                                 @RequestParam(required = false) Integer page,
                                                 @RequestParam(required = false) Integer size) {
        return ApiResponse.ok(orderService.adminList(from, to, qtype, q, status, page, size));
    }

    /** 엑셀 다운로드용: 검색 조건에 맞는 주문 전체 (페이지 구분 없음) */
    @GetMapping("/excel/orders")
    public ApiResponse<List<Order>> ordersExcel(@RequestParam(required = false) String from,
                                                @RequestParam(required = false) String to,
                                                @RequestParam(required = false) String qtype,
                                                @RequestParam(required = false) String q,
                                                @RequestParam(required = false) String status) {
        return ApiResponse.ok(orderService.adminExcelList(from, to, qtype, q, status));
    }

    @GetMapping("/orders/{orderNo}")
    public ApiResponse<Order> order(@PathVariable String orderNo) {
        return ApiResponse.ok(orderService.adminGet(orderNo));
    }

    /**
     * 주문처리상태 변경. 팝업의 [변경] 버튼과 [입금확인]/[주문취소]/[배송완료]/[반품완료] 버튼이 모두 이 API를 씁니다.
     * body: { status: 바꿀 상태, expected: 화면에 보이던 현재 상태, courier, trackingNo(배송중으로 바꿀 때) }
     */
    @PostMapping("/orders/{orderNo}/status")
    public ApiResponse<Order> changeStatus(@PathVariable String orderNo, @RequestBody AdminOrderRequest req) {
        orderService.adminChangeStatus(orderNo, req);
        return ApiResponse.ok(orderService.adminGet(orderNo));
    }

    @PostMapping("/orders/{orderNo}/tracking")           // 배송중 상태에서 택배사/송장번호 수정
    public ApiResponse<Order> tracking(@PathVariable String orderNo, @RequestBody AdminOrderRequest req) {
        orderService.adminUpdateTracking(orderNo, req);
        return ApiResponse.ok(orderService.adminGet(orderNo));
    }

    @PostMapping("/orders/{orderNo}/return-reject")      // 반품불가: 반품처리중 → 배송완료 (사유 필수)
    public ApiResponse<Order> returnReject(@PathVariable String orderNo, @RequestBody AdminOrderRequest req) {
        orderService.adminRejectReturn(orderNo, req);
        return ApiResponse.ok(orderService.adminGet(orderNo));
    }

    // ---------- 상품 ----------
    @GetMapping("/products")
    public ApiResponse<Map<String, Object>> products(@RequestParam(required = false) String from,
                                                     @RequestParam(required = false) String to,
                                                     @RequestParam(required = false) String qtype,
                                                     @RequestParam(required = false) String q,
                                                     @RequestParam(required = false) String status,
                                                     @RequestParam(required = false) Integer page,
                                                     @RequestParam(required = false) Integer size) {
        return ApiResponse.ok(productService.adminList(from, to, qtype, q, status, page, size));
    }

    /** 엑셀 다운로드용: 검색 조건에 맞는 상품 전체 (페이지 구분 없음) */
    @GetMapping("/excel/products")
    public ApiResponse<List<Product>> productsExcel(@RequestParam(required = false) String from,
                                                    @RequestParam(required = false) String to,
                                                    @RequestParam(required = false) String qtype,
                                                    @RequestParam(required = false) String q,
                                                    @RequestParam(required = false) String status) {
        return ApiResponse.ok(productService.adminExcelList(from, to, qtype, q, status));
    }

    @GetMapping("/products/{id}")
    public ApiResponse<Product> product(@PathVariable Long id) {
        return ApiResponse.ok(productService.adminGet(id));
    }

    @PostMapping("/products")
    public ApiResponse<Product> createProduct(@RequestBody Product p) {
        return ApiResponse.ok(productService.create(p));
    }

    @PutMapping("/products/{id}")
    public ApiResponse<Void> updateProduct(@PathVariable Long id, @RequestBody Product p) {
        productService.update(id, p);
        return ApiResponse.done("저장되었습니다.");
    }

    @PostMapping("/products/status")
    public ApiResponse<Void> productStatus(@RequestBody IdsRequest req) {
        productService.setStatus(req.getIds(), req.getStatus());
        return ApiResponse.done("상품 상태가 변경되었습니다.");
    }

    @PostMapping("/products/delete")
    public ApiResponse<Void> deleteProducts(@RequestBody IdsRequest req) {
        productService.delete(req.getIds());
        return ApiResponse.done("삭제되었습니다.");
    }

    // ---------- 고객 ----------
    @GetMapping("/customers")
    public ApiResponse<PageResult<Member>> customers(@RequestParam(required = false) String from,
                                                     @RequestParam(required = false) String to,
                                                     @RequestParam(required = false) String qtype,
                                                     @RequestParam(required = false) String q,
                                                     @RequestParam(required = false) Integer page,
                                                     @RequestParam(required = false) Integer size) {
        return ApiResponse.ok(memberService.adminList(from, to, qtype, q, page, size));
    }

    /** 엑셀 다운로드용: 검색 조건에 맞는 고객 전체 (페이지 구분 없음) */
    @GetMapping("/excel/customers")
    public ApiResponse<List<Member>> customersExcel(@RequestParam(required = false) String from,
                                                    @RequestParam(required = false) String to,
                                                    @RequestParam(required = false) String qtype,
                                                    @RequestParam(required = false) String q) {
        return ApiResponse.ok(memberService.adminExcelList(from, to, qtype, q));
    }

    @GetMapping("/customers/{memberId}")
    public ApiResponse<Member> customer(@PathVariable String memberId) {
        return ApiResponse.ok(memberService.adminGet(memberId));
    }

    @PostMapping("/customers/{memberId}/delete")
    public ApiResponse<Void> deleteCustomer(@PathVariable String memberId) {
        memberService.adminDelete(memberId);
        return ApiResponse.done("탈퇴 처리되었습니다.");
    }

    // ---------- 공지 ----------
    @GetMapping("/notices")
    public ApiResponse<PageResult<Notice>> notices(@RequestParam(required = false) Integer page,
                                                   @RequestParam(required = false) Integer size) {
        return ApiResponse.ok(noticeService.list(page, size));
    }

    @GetMapping("/notices/{id}")
    public ApiResponse<Notice> notice(@PathVariable Long id) {
        return ApiResponse.ok(noticeService.get(id));
    }

    @PostMapping("/notices")
    public ApiResponse<Notice> createNotice(@RequestBody Notice n) {
        return ApiResponse.ok(noticeService.create(n));
    }

    @PutMapping("/notices/{id}")
    public ApiResponse<Void> updateNotice(@PathVariable Long id, @RequestBody Notice n) {
        noticeService.update(id, n);
        return ApiResponse.done("저장되었습니다.");
    }

    @PostMapping("/notices/{id}/featured")
    public ApiResponse<Void> featured(@PathVariable Long id) {
        noticeService.toggleFeatured(id);
        return ApiResponse.done("대표 게시글 설정이 변경되었습니다.");
    }

    @PostMapping("/notices/delete")
    public ApiResponse<Void> deleteNotices(@RequestBody IdsRequest req) {
        noticeService.delete(req.getIds());
        return ApiResponse.done("삭제되었습니다.");
    }

    // ---------- 문의 ----------
    @GetMapping("/inquiries")
    public ApiResponse<PageResult<Inquiry>> inquiries(@RequestParam(required = false) Integer page,
                                                      @RequestParam(required = false) Integer size) {
        return ApiResponse.ok(inquiryService.adminList(page, size));
    }

    @GetMapping("/inquiries/{id}")
    public ApiResponse<Inquiry> inquiry(@PathVariable Long id, javax.servlet.http.HttpSession s) {
        return ApiResponse.ok(inquiryService.get(com.company.shop.common.Sessions.require(s), id));
    }

    @PostMapping("/inquiries/{id}/answer")
    public ApiResponse<Void> answer(@PathVariable Long id, @RequestBody Inquiry in) {
        inquiryService.answer(id, in.getAnswer());
        return ApiResponse.done("답변이 등록되었습니다.");
    }

    // ---------- 메인 배너 ----------
    @GetMapping("/banners")
    public ApiResponse<Map<String, Object>> banners() {
        return ApiResponse.ok(bannerService.adminList());
    }

    @PostMapping("/banners")
    public ApiResponse<Void> createBanner(@RequestBody Banner b) {
        bannerService.create(b);
        return ApiResponse.done("배너가 등록되었습니다.");
    }

    @PutMapping("/banners/{id}")
    public ApiResponse<Void> updateBanner(@PathVariable Long id, @RequestBody Banner b) {
        bannerService.update(id, b);
        return ApiResponse.done("저장되었습니다.");
    }

    @PostMapping("/banners/{id}/delete")
    public ApiResponse<Void> deleteBanner(@PathVariable Long id) {
        bannerService.delete(id);
        return ApiResponse.done("삭제되었습니다.");
    }

    @PostMapping("/banners/order")
    public ApiResponse<Void> orderBanners(@RequestBody IdsRequest req) {
        bannerService.reorder(req.getIds());
        return ApiResponse.done("순서가 변경되었습니다.");
    }

    @PostMapping("/banners/seconds")
    public ApiResponse<Void> bannerSeconds(@RequestBody Map<String, Integer> body) {
        bannerService.setSeconds(body.get("seconds"));
        return ApiResponse.done("저장되었습니다.");
    }
}
