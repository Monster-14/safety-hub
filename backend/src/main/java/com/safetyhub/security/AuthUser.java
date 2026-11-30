package com.safetyhub.security;

import com.safetyhub.common.Role;

public record AuthUser(Long id, String username, String displayName, Role role) {
    public boolean admin() {
        return role == Role.ADMIN;
    }
}
