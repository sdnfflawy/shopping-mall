package com.company.shop.controller;

import com.company.shop.common.ApiResponse;
import com.company.shop.common.PageResult;
import com.company.shop.domain.Notice;
import com.company.shop.service.NoticeService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {
    
    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping
    public ApiResponse<PageResult<Notice>> list(@RequestParam(required = false) Integer page,
                                                @RequestParam(required = false) Integer size) {
        return ApiResponse.ok(noticeService.list(page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<Notice> get(@PathVariable Long id) {
        return ApiResponse.ok(noticeService.get(id));
    }

}