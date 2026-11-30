package com.safetyhub.pojo.dto;

import java.util.List;

import com.safetyhub.common.Visibility;

public record PostDraftDTO(String title, String summary, String contentMd, Long categoryId, Visibility visibility,
                        List<String> tags, List<Long> attachmentIds) {
}
