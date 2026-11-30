package com.safetyhub.pojo.dto;

import com.safetyhub.common.Role;

public record UpdateUserDTO(String displayName, Role role, Boolean enabled, String email) {
}
