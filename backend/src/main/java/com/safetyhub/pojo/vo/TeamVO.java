package com.safetyhub.pojo.vo;

import java.util.List;

public record TeamVO(List<MemberVO> advisor, List<MemberVO> current, List<MemberVO> alumni) {
}
