package com.safetyhub.pojo.vo;

import java.util.List;

public record DirectionVO(Long id, String code, String name, String summary, String description, List<ProjectVO> projects) {
}
