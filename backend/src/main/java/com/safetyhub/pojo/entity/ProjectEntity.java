package com.safetyhub.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("research_projects")
public class ProjectEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long directionId;
    private String title;
    private String summary;
    private Integer sortOrder;
    private Boolean published;
}
