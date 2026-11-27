package com.company.shop.service;

import com.company.shop.common.BizException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
public class FileService {

    private static final Set<String> EXT = new HashSet<String>(Arrays.asList("jpg", "jpeg", "png", "gif", "webp"));

    @Value("${shop.upload-dir:./uploads}")
    private String uploadDir;

    /** 이미지만 저장하고 접근 주소(/uploads/yyyyMM/랜덤.확장자)를 돌려줍니다. 파일명은 서버가 새로 만듭니다. */
    public String saveImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("파일을 선택하세요.");
        }
        String orig = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        int dot = orig.lastIndexOf('.');
        String ext = dot < 0 ? "" : orig.substring(dot + 1).toLowerCase();
        String ct = file.getContentType();
        if (!EXT.contains(ext) || ct == null || !ct.startsWith("image/")) {
            throw new BizException("jpg, png, gif, webp 이미지만 올릴 수 있습니다.");
        }
        String sub = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(sub);
            Files.createDirectories(dir);
            String name = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            file.transferTo(dir.resolve(name).toFile());
            return "/uploads/" + sub + "/" + name;
        } catch (IOException e) {
            throw new BizException("파일 저장에 실패했습니다.");
        }
    }
    
}