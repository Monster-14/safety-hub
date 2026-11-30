package com.safetyhub.pojo.dto;

import java.util.List;

public record HomeDTO(String intro, String footerNote, List<Long> postIds) {
}
