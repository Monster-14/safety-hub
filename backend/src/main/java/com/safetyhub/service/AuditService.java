package com.safetyhub.service;

import com.safetyhub.common.PageResult;
import com.safetyhub.pojo.vo.AuditLogVO;

public interface AuditService {
    void log(Long actorId, String action, String targetType, Long targetId, String detail);

    PageResult<AuditLogVO> list(int page, int size);
}
