package com.safetyhub.pojo.vo;

public record ProjectVO(Long id, Long directionId, String title, String summary, Integer sortOrder, Boolean published) {
}
