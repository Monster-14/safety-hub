package com.safetyhub.mapper;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.safetyhub.pojo.query.ResourceCardRow;


public interface ResourceQueryMapper {
    IPage<ResourceCardRow> searchPublished(Page<ResourceCardRow> page,
                                          @Param("member") boolean member,
                                          @Param("keyword") String keyword,
                                          @Param("category") String category);
}
