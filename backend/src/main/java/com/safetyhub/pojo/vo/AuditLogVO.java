package com.safetyhub.pojo.vo;

import java.time.LocalDateTime;

public record AuditLogVO(Long id, Long actorId, String action, String targetType, Long targetId, String detail,
                           LocalDateTime createdAt) {
}
