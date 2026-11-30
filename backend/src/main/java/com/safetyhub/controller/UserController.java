package com.safetyhub.controller;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.safetyhub.common.PageResult;
import com.safetyhub.common.Result;
import com.safetyhub.pojo.dto.CreateUserDTO;
import com.safetyhub.pojo.dto.ProfileDTO;
import com.safetyhub.pojo.dto.UpdateUserDTO;
import com.safetyhub.security.CurrentUser;
import com.safetyhub.service.UserService;
import com.safetyhub.pojo.vo.UserVO;

@RestController
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PutMapping("/api/me")
    public Result<UserVO> updateMe(@Valid @RequestBody ProfileDTO request) {
        return Result.success(userService.updateProfile(CurrentUser.require(), request.displayName(), request.email(), request.bio()));
    }

    @GetMapping("/api/admin/users")
    public Result<PageResult<UserVO>> list(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestParam(required = false) String keyword) {
        CurrentUser.requireAdmin();
        return Result.success(userService.list(page, size, keyword));
    }

    @PostMapping("/api/admin/users")
    public Result<UserVO> create(@Valid @RequestBody CreateUserDTO request) {
        return Result.success(userService.create(CurrentUser.requireAdmin(), request.username(), request.password(), request.displayName(), request.role()));
    }

    @PatchMapping("/api/admin/users/{id}")
    public Result<UserVO> update(@PathVariable Long id, @Valid @RequestBody UpdateUserDTO request) {
        return Result.success(userService.update(CurrentUser.requireAdmin(), id, request.displayName(), request.role(), request.enabled(), request.email()));
    }
}
