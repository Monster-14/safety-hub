package com.safetyhub.pojo.vo;

import java.time.LocalDateTime;

public record ResourceDetailVO(Long id, Long revisionId, String name, String summary, String category, String versionLabel,
                             String platform, String sourceNote, String descriptionMd, String externalUrl, String visibility,
                             String status, String reviewNote, String authorName, Long authorId, FileSummaryVO file,
                             boolean showingPublished, LocalDateTime publishedAt) {
}
