package com.safetyhub.pojo.vo;

public record DirectionAdminVO(Long id, String code, String name, String summary, String description, Integer sortOrder,
                                 Boolean published) {
}
