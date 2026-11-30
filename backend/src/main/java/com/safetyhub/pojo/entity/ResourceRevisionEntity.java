package com.safetyhub.pojo.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.safetyhub.common.RevisionStatus;
import com.safetyhub.common.Visibility;

import lombok.Data;

@Data
@TableName("resource_revisions")
public class ResourceRevisionEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long resourceId;
    private String name;
    private String summary;
    private String category;
    private String versionLabel;
    private String platform;
    private String sourceNote;
    private String descriptionMd;
    private String externalUrl;
    private Visibility visibility;
    private RevisionStatus status;
    private String reviewNote;
    private Long reviewerId;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
}
