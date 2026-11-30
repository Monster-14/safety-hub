package com.safetyhub.pojo.dto;

import com.safetyhub.common.Visibility;

public record ResourceDraftDTO(String name, String summary, String category, String versionLabel, String platform,
                            String sourceNote, String descriptionMd, String externalUrl, Visibility visibility,
                            Long fileId, boolean clearFile) {
}
