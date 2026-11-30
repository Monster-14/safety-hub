package com.safetyhub.pojo.vo;

import java.time.LocalDateTime;

public record PostReviewCardVO(Long id, Long revisionId, String title, String authorName, String visibility,
                             LocalDateTime submittedAt) {
}
