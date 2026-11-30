package com.safetyhub.service.impl;

import com.safetyhub.service.AuditService;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.safetyhub.common.PageResult;
import com.safetyhub.common.Pages;
import com.safetyhub.common.Texts;
import com.safetyhub.pojo.entity.AuditLogEntity;
import com.safetyhub.mapper.AuditLogMapper;
import com.safetyhub.pojo.vo.AuditLogVO;


@Service
public class AuditServiceImpl implements AuditService {
private final AuditLogMapper mapper;

public AuditServiceImpl(AuditLogMapper mapper) {
        this.mapper = mapper;
    }

public void log(Long actorId, String action, String targetType, Long targetId, String detail) {
        AuditLogEntity row = new AuditLogEntity();
        row.setActorId(actorId);
        row.setAction(action);
        row.setTargetType(targetType);
        row.setTargetId(targetId);
        row.setDetail(detail == null ? null : detail.substring(0, Math.min(detail.length(), 500)));
        row.setCreatedAt(Texts.now());
        mapper.insert(row);
    }

public PageResult<AuditLogVO> list(int page, int size) {
        Page<AuditLogEntity> result = mapper.selectPage(Pages.of(page, size),
                new LambdaQueryWrapper<AuditLogEntity>().orderByDesc(AuditLogEntity::getId));
        java.util.List<AuditLogVO> records = result.getRecords().stream()
                .map(row -> new AuditLogVO(row.getId(), row.getActorId(), row.getAction(), row.getTargetType(), row.getTargetId(),
                        row.getDetail(), row.getCreatedAt()))
                .toList();
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), records);
    }
}
