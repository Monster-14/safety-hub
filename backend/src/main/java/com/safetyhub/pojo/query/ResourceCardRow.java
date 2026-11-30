package com.safetyhub.pojo.query;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ResourceCardRow {
    private Long id;
    private Long revisionId;
    private String name;
    private String summary;
    private String category;
    private String versionLabel;
    private String platform;
    private String visibility;
    private LocalDateTime publishedAt;
    private String authorName;
}
