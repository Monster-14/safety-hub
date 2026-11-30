package com.safetyhub.pojo.dto;

public record ProjectDTO(Long id, Long directionId, String title, String summary, Integer sortOrder, Boolean published) {
}
