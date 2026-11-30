package com.safetyhub.pojo.entity;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("home_settings")
public class HomeSettingsEntity {
    @TableId
    private Integer id;
    private String intro;
    private String footerNote;
    private LocalDateTime updatedAt;
}
