package com.safetyhub.pojo.dto;

public record PublicationDTO(Long id, String title, String authors, Integer pubYear, String pubType, String venue,
                                 String url, String summary, Long directionId, Boolean featured, Boolean published) {
}
