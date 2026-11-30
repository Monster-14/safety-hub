package com.safetyhub.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("team_members")
public class TeamMemberEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String title;
    private String organization;
    private String groupType;
    private String bio;
    private String researchInterests;
    private String email;
    private Long photoFileId;
    private Integer sortOrder;
    private Boolean published;
}
