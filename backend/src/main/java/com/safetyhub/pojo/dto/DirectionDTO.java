package com.safetyhub.pojo.dto;

public record DirectionDTO(Long id, String code, String name, String summary, String description, Integer sortOrder,
                               Boolean published) {
}
