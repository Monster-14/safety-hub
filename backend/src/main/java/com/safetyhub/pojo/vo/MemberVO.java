package com.safetyhub.pojo.vo;

public record MemberVO(Long id, String name, String title, String organization, String groupType, String bio,
                         String researchInterests, String email, Long photoFileId) {
}
