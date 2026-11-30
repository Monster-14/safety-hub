package com.safetyhub.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.safetyhub.security.AuthUser;
import com.safetyhub.security.CurrentUser;

import jakarta.servlet.http.HttpServletResponse;
import com.safetyhub.common.Result;
import com.safetyhub.pojo.entity.FileAssetEntity;
import com.safetyhub.service.FileService;
import com.safetyhub.pojo.vo.FileSummaryVO;


@RestController
@RequestMapping("/api/files")
public class FileController {
    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping
    public Result<FileSummaryVO> upload(@RequestPart("file") MultipartFile file) {
        AuthUser user = CurrentUser.require();
        return Result.success(fileService.summary(fileService.store(file, user), null));
    }

    @GetMapping("/{id}")
    public void download(@PathVariable Long id, HttpServletResponse response) throws IOException {
        FileService.StoredFile stored = fileService.open(id, CurrentUser.optional().orElse(null));
        FileAssetEntity asset = stored.asset();
        String encoded = URLEncoder.encode(asset.getOriginalName(), StandardCharsets.UTF_8).replace("+", "%20");
        boolean inline = asset.getContentType().startsWith("image/");
        response.setContentType(asset.getContentType());
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, (inline ? "inline" : "attachment") + "; filename*=UTF-8''" + encoded);
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setContentLengthLong(asset.getSizeBytes());
        try (var input = stored.stream()) {
            input.transferTo(response.getOutputStream());
        }
    }
}
