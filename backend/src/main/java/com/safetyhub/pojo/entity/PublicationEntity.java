package com.safetyhub.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("publications")
public class PublicationEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    private String authors;
    private Integer pubYear;
    private String pubType;
    private String venue;
    private String url;
    private String summary;
    private Long directionId;
    private Boolean featured;
    private Boolean published;
}
