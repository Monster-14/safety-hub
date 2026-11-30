package com.safetyhub.pojo.entity;

import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("post_revision_tags")
public class PostRevisionTagEntity {
    private Long revisionId;
    private Long tagId;
}
