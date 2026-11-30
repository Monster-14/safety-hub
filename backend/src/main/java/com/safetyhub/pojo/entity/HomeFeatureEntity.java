package com.safetyhub.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@Data
@TableName("home_features")
public class HomeFeatureEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String kind;
    private Long refId;
    private Integer sortOrder;
}
