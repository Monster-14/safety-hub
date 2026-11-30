package com.safetyhub.pojo.query;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class PostCardRow {
    private Long id;
    private Long revisionId;
    private String title;
    private String summary;
    private String visibility;
    private LocalDateTime publishedAt;
    private String authorName;
    private Long categoryId;
    private String categoryName;
}
