package com.safetyhub.pojo.vo;

import java.time.LocalDateTime;

public record PostMineCardVO(Long id, String title, String status, String visibility, String reviewNote, boolean published,
                           LocalDateTime updatedAt) {
}
