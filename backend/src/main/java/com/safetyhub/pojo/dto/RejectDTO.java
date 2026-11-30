package com.safetyhub.pojo.dto;

import jakarta.validation.constraints.NotNull;

public record RejectDTO(@NotNull Long revisionId, String reason) {
}
