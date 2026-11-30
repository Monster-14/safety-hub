package com.safetyhub.pojo.vo;

import java.time.LocalDateTime;

public record ResourceReviewCardVO(Long id, Long revisionId, String name, String authorName, LocalDateTime submittedAt) {
}
