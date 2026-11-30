package com.safetyhub.service;

import com.safetyhub.common.PageResult;
import com.safetyhub.pojo.dto.ResourceDraftDTO;
import com.safetyhub.security.AuthUser;
import com.safetyhub.pojo.vo.ResourceCardVO;
import com.safetyhub.pojo.vo.ResourceDetailVO;
import com.safetyhub.pojo.vo.ResourceMineCardVO;
import com.safetyhub.pojo.vo.ResourceReviewCardVO;

public interface ResourceService {
    PageResult<ResourceCardVO> published(AuthUser user, int page, int size, String keyword, String category);

    ResourceDetailVO publishedDetail(AuthUser user, Long id);

    ResourceDetailVO preview(AuthUser user, Long id);

    PageResult<ResourceMineCardVO> mine(AuthUser user, int page, int size);

    PageResult<ResourceReviewCardVO> pending(int page, int size);

    ResourceDetailVO create(AuthUser author, ResourceDraftDTO draft);

    ResourceDetailVO update(AuthUser author, Long id, ResourceDraftDTO draft);

    ResourceDetailVO submit(AuthUser author, Long id);

    ResourceDetailVO withdraw(AuthUser author, Long id);

    void approve(AuthUser admin, Long id, Long revisionId);

    void reject(AuthUser admin, Long id, Long revisionId, String reason);

    void setPublished(AuthUser admin, Long id, boolean published);
}
