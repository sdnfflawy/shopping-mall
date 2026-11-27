package com.company.shop.controller;

import com.company.shop.common.ApiResponse;
import com.company.shop.service.FileService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collections;
import java.util.Map;

/** 이미지 업로드(로그인 필요). 상품 이미지/상세설명 이미지/후기 이미지에 공통으로 사용 */
@RestController
@RequestMapping("/api/uploads")
public class UploadController {
    
    private final FileService fileService;

    public UploadController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping
    public ApiResponse<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(Collections.singletonMap("url", fileService.saveImage(file)));
    }

}