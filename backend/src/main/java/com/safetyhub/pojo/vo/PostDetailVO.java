package com.safetyhub.pojo.vo;

import java.time.LocalDateTime;
import java.util.List;

public record PostDetailVO(Long id, Long revisionId, String title, String summary, String contentMd, String visibility,
                         String status, String reviewNote, String authorName, Long authorId, Long categoryId,
                         String categoryName, List<String> tags, List<FileSummaryVO> attachments, boolean showingPublished,
                         LocalDateTime publishedAt, LocalDateTime updatedAt) {
}
