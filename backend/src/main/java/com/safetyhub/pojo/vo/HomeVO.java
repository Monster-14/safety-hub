package com.safetyhub.pojo.vo;

import java.util.List;

public record HomeVO(String intro, String footerNote, List<DirectionVO> directions, MemberVO advisor,
                       List<PostCardVO> featuredPosts, List<PostCardVO> latestPosts, List<PublicationVO> publications,
                       List<ResourceCardVO> resources) {
}
