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
import com.safetyhub.pojo.dto.PostDraftDTO;
import com.safetyhub.pojo.dto.PublishDTO;
import com.safetyhub.pojo.dto.RejectDTO;
import com.safetyhub.pojo.dto.RevisionDTO;
import com.safetyhub.security.CurrentUser;
import com.safetyhub.service.PostService;
import com.safetyhub.pojo.vo.PostCardVO;
import com.safetyhub.pojo.vo.PostDetailVO;
import com.safetyhub.pojo.vo.PostMineCardVO;
import com.safetyhub.pojo.vo.PostReviewCardVO;

@RestController
public class PostController {
    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/api/posts")
    public Result<PageResult<PostCardVO>> list(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) Long categoryId,
                                             @RequestParam(required = false) String tag) {
        return Result.success(postService.published(CurrentUser.optional().orElse(null), page, size, keyword, categoryId, tag));
    }

    @GetMapping("/api/posts/{id}")
    public Result<PostDetailVO> detail(@PathVariable Long id) {
        return Result.success(postService.publishedDetail(CurrentUser.optional().orElse(null), id));
    }

    @GetMapping("/api/me/posts")
    public Result<PageResult<PostMineCardVO>> mine(@RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        return Result.success(postService.mine(CurrentUser.require(), page, size));
    }

    @GetMapping("/api/me/posts/{id}")
    public Result<PostDetailVO> preview(@PathVariable Long id) {
        return Result.success(postService.preview(CurrentUser.require(), id));
    }

    @PostMapping("/api/me/posts")
    public Result<PostDetailVO> create(@RequestBody PostDraftDTO request) {
        return Result.success(postService.create(CurrentUser.require(), request));
    }

    @PutMapping("/api/me/posts/{id}")
    public Result<PostDetailVO> update(@PathVariable Long id, @RequestBody PostDraftDTO request) {
        return Result.success(postService.update(CurrentUser.require(), id, request));
    }

    @PostMapping("/api/me/posts/{id}/submit")
    public Result<PostDetailVO> submit(@PathVariable Long id) {
        return Result.success(postService.submit(CurrentUser.require(), id));
    }

    @PostMapping("/api/me/posts/{id}/withdraw")
    public Result<PostDetailVO> withdraw(@PathVariable Long id) {
        return Result.success(postService.withdraw(CurrentUser.require(), id));
    }

    @GetMapping("/api/admin/posts/pending")
    public Result<PageResult<PostReviewCardVO>> pending(@RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "10") int size) {
        CurrentUser.requireAdmin();
        return Result.success(postService.pending(page, size));
    }

    @PostMapping("/api/admin/posts/{id}/approve")
    public Result<Void> approve(@PathVariable Long id, @Valid @RequestBody RevisionDTO request) {
        postService.approve(CurrentUser.requireAdmin(), id, request.revisionId());
        return Result.success();
    }

    @PostMapping("/api/admin/posts/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @Valid @RequestBody RejectDTO request) {
        postService.reject(CurrentUser.requireAdmin(), id, request.revisionId(), request.reason());
        return Result.success();
    }

    @PostMapping("/api/admin/posts/{id}/publish")
    public Result<Void> publish(@PathVariable Long id, @RequestBody PublishDTO request) {
        postService.setPublished(CurrentUser.requireAdmin(), id, request.published());
        return Result.success();
    }
}
