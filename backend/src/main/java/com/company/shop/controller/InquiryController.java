package com.company.shop.controller;

import com.company.shop.common.ApiResponse;
import com.company.shop.common.PageResult;
import com.company.shop.common.Sessions;
import com.company.shop.domain.Inquiry;
import com.company.shop.service.InquiryService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/inquiries")
public class InquiryController {
    
    private final InquiryService inquiryService;

    public InquiryController(InquiryService inquiryService) {
        this.inquiryService = inquiryService;
    }

    /** 목록은 누구나(작성자 마스킹). 상세는 본인만 */
    @GetMapping
    public ApiResponse<PageResult<Inquiry>> list(@RequestParam(required = false) Integer page,
                                                 @RequestParam(required = false) Integer size,
                                                 HttpServletRequest request) {
        return ApiResponse.ok(inquiryService.list(Sessions.get(request.getSession(false)), page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<Inquiry> get(@PathVariable Long id, HttpSession s) {
        return ApiResponse.ok(inquiryService.get(Sessions.require(s), id));
    }

    @PostMapping
    public ApiResponse<Void> create(@RequestBody Inquiry in, HttpSession s) {
        inquiryService.create(Sessions.require(s).getMemberId(), in);
        return ApiResponse.done("문의가 등록되었습니다.");
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody Inquiry in, HttpSession s) {
        inquiryService.update(Sessions.require(s), id, in);
        return ApiResponse.done("문의가 수정되었습니다.");
    }

}