package com.safetyhub.pojo.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("file_links")
public class FileLinkEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long fileId;
    private String ownerType;
    private Long ownerId;
    private String purpose;
    private LocalDateTime createdAt;
}
