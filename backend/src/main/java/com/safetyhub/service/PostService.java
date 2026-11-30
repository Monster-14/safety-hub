package com.safetyhub.service;

import com.safetyhub.common.PageResult;
import com.safetyhub.pojo.dto.PostDraftDTO;
import com.safetyhub.security.AuthUser;
import com.safetyhub.pojo.vo.PostCardVO;
import com.safetyhub.pojo.vo.PostDetailVO;
import com.safetyhub.pojo.vo.PostMineCardVO;
import com.safetyhub.pojo.vo.PostReviewCardVO;

public interface PostService {
    PageResult<PostCardVO> published(AuthUser user, int page, int size, String keyword, Long categoryId, String tag);

    PostDetailVO publishedDetail(AuthUser user, Long id);

    PostDetailVO preview(AuthUser user, Long id);

    PageResult<PostMineCardVO> mine(AuthUser user, int page, int size);

    PageResult<PostReviewCardVO> pending(int page, int size);

    PostDetailVO create(AuthUser author, PostDraftDTO draft);

    PostDetailVO update(AuthUser author, Long id, PostDraftDTO draft);

    PostDetailVO submit(AuthUser author, Long id);

    PostDetailVO withdraw(AuthUser author, Long id);

    void approve(AuthUser admin, Long id, Long revisionId);

    void reject(AuthUser admin, Long id, Long revisionId, String reason);

    void setPublished(AuthUser admin, Long id, boolean published);
}
