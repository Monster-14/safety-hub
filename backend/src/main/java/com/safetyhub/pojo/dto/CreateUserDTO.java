package com.safetyhub.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.safetyhub.common.Role;

public record CreateUserDTO(@NotBlank String username, @NotBlank String password, @NotBlank String displayName, @NotNull Role role) {
}
