package com.safetyhub.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.safetyhub.common.Result;
import com.safetyhub.pojo.dto.LoginDTO;
import com.safetyhub.pojo.dto.PasswordDTO;
import com.safetyhub.pojo.entity.UserEntity;
import com.safetyhub.security.AuthUser;
import com.safetyhub.security.CurrentUser;
import com.safetyhub.security.JwtService;
import com.safetyhub.service.UserService;
import com.safetyhub.pojo.vo.TokenVO;
import com.safetyhub.pojo.vo.UserVO;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public Result<TokenVO> login(@Valid @RequestBody LoginDTO request, HttpServletResponse response) {
        UserEntity user = userService.authenticate(request.username(), request.password());
        String token = userService.issue(user);
        jwtService.writeCookie(response, token);
        return Result.success(new TokenVO(token, userService.view(user)));
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletResponse response) {
        AuthUser user = CurrentUser.require();
        userService.logout(user);
        jwtService.clearCookie(response);
        return Result.success();
    }

    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.success(userService.view(CurrentUser.require()));
    }

    @PutMapping("/password")
    public Result<TokenVO> password(@Valid @RequestBody PasswordDTO request, HttpServletResponse response) {
        AuthUser user = CurrentUser.require();
        String token = userService.changePassword(user, request.oldPassword(), request.newPassword());
        jwtService.writeCookie(response, token);
        return Result.success(new TokenVO(token, userService.view(user)));
    }
}
