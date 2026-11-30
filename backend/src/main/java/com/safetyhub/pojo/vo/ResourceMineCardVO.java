package com.safetyhub.pojo.vo;

import java.time.LocalDateTime;

public record ResourceMineCardVO(Long id, String name, String status, String visibility, String reviewNote, boolean published,
                               LocalDateTime updatedAt) {
}
