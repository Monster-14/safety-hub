package com.safetyhub.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordDTO(@NotBlank @Size(max = 72) String oldPassword, @NotBlank @Size(max = 72) String newPassword) {
}
