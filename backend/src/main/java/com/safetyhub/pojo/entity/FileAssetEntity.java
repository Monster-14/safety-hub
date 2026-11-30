package com.safetyhub.pojo.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("file_assets")
public class FileAssetEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String storageKey;
    private String originalName;
    private String contentType;
    private String extension;
    private Long sizeBytes;
    private String checksumSha256;
    private Long uploaderId;
    private LocalDateTime createdAt;
}
