package com.safetyhub.mapper;

import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.safetyhub.pojo.query.PostCardRow;


public interface PostQueryMapper {
    IPage<PostCardRow> searchPublished(Page<PostCardRow> page,
                                      @Param("member") boolean member,
                                      @Param("keyword") String keyword,
                                      @Param("categoryId") Long categoryId,
                                      @Param("tag") String tag);
}
