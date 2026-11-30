package com.safetyhub.pojo.dto;

public record MemberDTO(Long id, String name, String title, String organization, String groupType, String bio,
                            String researchInterests, String email, Long photoFileId, Integer sortOrder, Boolean published) {
}
