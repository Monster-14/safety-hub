package com.safetyhub.security;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.safetyhub.exception.ApiException;
import com.safetyhub.exception.ErrorCode;

public final class CurrentUser {
    private CurrentUser() {
    }

    public static Optional<AuthUser> optional() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthUser user)) {
            return Optional.empty();
        }
        return Optional.of(user);
    }

    public static AuthUser require() {
        return optional().orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED, "请先登录"));
    }

    public static AuthUser requireAdmin() {
        AuthUser user = require();
        if (!user.admin()) {
            throw new ApiException(ErrorCode.FORBIDDEN, "没有访问权限");
        }
        return user;
    }
}
