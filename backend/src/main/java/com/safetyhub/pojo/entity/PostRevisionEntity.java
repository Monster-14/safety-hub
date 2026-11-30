package com.safetyhub.pojo.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import com.safetyhub.common.RevisionStatus;
import com.safetyhub.common.Visibility;

import lombok.Data;

@Data
@TableName("post_revisions")
public class PostRevisionEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long postId;
    private String title;
    private String summary;
    private String contentMd;
    private Long categoryId;
    private Visibility visibility;
    private RevisionStatus status;
    private String reviewNote;
    private Long reviewerId;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
}
