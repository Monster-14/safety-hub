package com.safetyhub.pojo.vo;

import java.time.LocalDateTime;

public record ResourceCardVO(Long id, String name, String summary, String category, String versionLabel, String platform,
                           String visibility, LocalDateTime publishedAt, String authorName) {
}
