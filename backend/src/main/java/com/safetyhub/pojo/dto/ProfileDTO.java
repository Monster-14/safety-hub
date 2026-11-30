package com.safetyhub.pojo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileDTO(@NotBlank @Size(max = 64) String displayName, @Size(max = 128) String email, @Size(max = 500) String bio) {
}
