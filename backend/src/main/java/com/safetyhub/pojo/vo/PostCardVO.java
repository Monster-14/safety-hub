package com.safetyhub.pojo.vo;

import java.time.LocalDateTime;
import java.util.List;

public record PostCardVO(Long id, String title, String summary, String visibility, String authorName, String categoryName,
                       List<String> tags, LocalDateTime publishedAt) {
}
