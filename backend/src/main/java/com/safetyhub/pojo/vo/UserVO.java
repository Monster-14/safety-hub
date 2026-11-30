package com.safetyhub.pojo.vo;

public record UserVO(Long id, String username, String displayName, String role, String email, String bio, boolean enabled) {
}
