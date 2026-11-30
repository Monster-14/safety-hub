package com.safetyhub.controller;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.safetyhub.common.PageResult;
import com.safetyhub.common.Result;
import com.safetyhub.pojo.dto.PublishDTO;
import com.safetyhub.pojo.dto.RejectDTO;
import com.safetyhub.pojo.dto.ResourceDraftDTO;
import com.safetyhub.pojo.dto.RevisionDTO;
import com.safetyhub.security.CurrentUser;
import com.safetyhub.service.ResourceService;
import com.safetyhub.pojo.vo.ResourceCardVO;
import com.safetyhub.pojo.vo.ResourceDetailVO;
import com.safetyhub.pojo.vo.ResourceMineCardVO;
import com.safetyhub.pojo.vo.ResourceReviewCardVO;

@RestController
public class ResourceController {
    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping("/api/resources")
    public Result<PageResult<ResourceCardVO>> list(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size,
                                                 @RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) String category) {
        return Result.success(resourceService.published(CurrentUser.optional().orElse(null), page, size, keyword, category));
    }

    @GetMapping("/api/resources/{id}")
    public Result<ResourceDetailVO> detail(@PathVariable Long id) {
        return Result.success(resourceService.publishedDetail(CurrentUser.optional().orElse(null), id));
    }

    @GetMapping("/api/me/resources")
    public Result<PageResult<ResourceMineCardVO>> mine(@RequestParam(defaultValue = "1") int page,
                                                     @RequestParam(defaultValue = "10") int size) {
        return Result.success(resourceService.mine(CurrentUser.require(), page, size));
    }

    @GetMapping("/api/me/resources/{id}")
    public Result<ResourceDetailVO> preview(@PathVariable Long id) {
        return Result.success(resourceService.preview(CurrentUser.require(), id));
    }

    @PostMapping("/api/me/resources")
    public Result<ResourceDetailVO> create(@RequestBody ResourceDraftDTO request) {
        return Result.success(resourceService.create(CurrentUser.require(), request));
    }

    @PutMapping("/api/me/resources/{id}")
    public Result<ResourceDetailVO> update(@PathVariable Long id, @RequestBody ResourceDraftDTO request) {
        return Result.success(resourceService.update(CurrentUser.require(), id, request));
    }

    @PostMapping("/api/me/resources/{id}/submit")
    public Result<ResourceDetailVO> submit(@PathVariable Long id) {
        return Result.success(resourceService.submit(CurrentUser.require(), id));
    }

    @PostMapping("/api/me/resources/{id}/withdraw")
    public Result<ResourceDetailVO> withdraw(@PathVariable Long id) {
        return Result.success(resourceService.withdraw(CurrentUser.require(), id));
    }

    @GetMapping("/api/admin/resources/pending")
    public Result<PageResult<ResourceReviewCardVO>> pending(@RequestParam(defaultValue = "1") int page,
                                                         @RequestParam(defaultValue = "10") int size) {
        CurrentUser.requireAdmin();
        return Result.success(resourceService.pending(page, size));
    }

    @PostMapping("/api/admin/resources/{id}/approve")
    public Result<Void> approve(@PathVariable Long id, @Valid @RequestBody RevisionDTO request) {
        resourceService.approve(CurrentUser.requireAdmin(), id, request.revisionId());
        return Result.success();
    }

    @PostMapping("/api/admin/resources/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @Valid @RequestBody RejectDTO request) {
        resourceService.reject(CurrentUser.requireAdmin(), id, request.revisionId(), request.reason());
        return Result.success();
    }

    @PostMapping("/api/admin/resources/{id}/publish")
    public Result<Void> publish(@PathVariable Long id, @RequestBody PublishDTO request) {
        resourceService.setPublished(CurrentUser.requireAdmin(), id, request.published());
        return Result.success();
    }
}
