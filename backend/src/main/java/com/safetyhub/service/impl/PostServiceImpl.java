package com.safetyhub.service.impl;

import com.safetyhub.service.PostService;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.safetyhub.service.AuditService;
import com.safetyhub.pojo.entity.CategoryEntity;
import com.safetyhub.mapper.CategoryMapper;
import com.safetyhub.pojo.entity.TagEntity;
import com.safetyhub.mapper.TagMapper;
import com.safetyhub.exception.ApiException;
import com.safetyhub.exception.ErrorCode;
import com.safetyhub.common.PageResult;
import com.safetyhub.common.Pages;
import com.safetyhub.common.RevisionStatus;
import com.safetyhub.common.Texts;
import com.safetyhub.common.Visibility;
import com.safetyhub.service.FileService;
import com.safetyhub.security.AuthUser;
import com.safetyhub.pojo.entity.UserEntity;
import com.safetyhub.mapper.UserMapper;
import com.safetyhub.pojo.dto.PostDraftDTO;
import com.safetyhub.pojo.query.PostCardRow;
import com.safetyhub.pojo.vo.PostCardVO;
import com.safetyhub.pojo.vo.PostDetailVO;
import com.safetyhub.pojo.vo.PostMineCardVO;
import com.safetyhub.pojo.vo.PostReviewCardVO;
import com.safetyhub.pojo.entity.PostEntity;
import com.safetyhub.mapper.PostMapper;
import com.safetyhub.mapper.PostQueryMapper;
import com.safetyhub.pojo.entity.PostRevisionEntity;
import com.safetyhub.mapper.PostRevisionMapper;
import com.safetyhub.mapper.PostRevisionTagMapper;


@Service
public class PostServiceImpl implements PostService {
private final PostMapper postMapper;

private final PostRevisionMapper revisionMapper;

private final PostRevisionTagMapper tagLinkMapper;

private final PostQueryMapper queryMapper;

private final CategoryMapper categoryMapper;

private final TagMapper tagMapper;

private final UserMapper userMapper;

private final FileService fileService;

private final AuditService auditService;

public PostServiceImpl(PostMapper postMapper, PostRevisionMapper revisionMapper, PostRevisionTagMapper tagLinkMapper,
                       PostQueryMapper queryMapper, CategoryMapper categoryMapper, TagMapper tagMapper,
                       UserMapper userMapper, FileService fileService, AuditService auditService) {
        this.postMapper = postMapper;
        this.revisionMapper = revisionMapper;
        this.tagLinkMapper = tagLinkMapper;
        this.queryMapper = queryMapper;
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
        this.userMapper = userMapper;
        this.fileService = fileService;
        this.auditService = auditService;
    }

public PageResult<PostCardVO> published(AuthUser user, int page, int size, String keyword, Long categoryId, String tag) {
        Page<PostCardRow> result = (Page<PostCardRow>) queryMapper.searchPublished(Pages.of(page, size), user != null,
                Texts.like(keyword), categoryId, Texts.blankToNull(tag));
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), cards(result.getRecords()));
    }

public PostDetailVO publishedDetail(AuthUser user, Long id) {
        PostEntity post = postMapper.selectById(id);
        if (post == null || !Boolean.TRUE.equals(post.getPublished()) || post.getPublishedRevisionId() == null) {
            throw missing();
        }
        PostRevisionEntity revision = revisionMapper.selectById(post.getPublishedRevisionId());
        if (revision == null || revision.getStatus() != RevisionStatus.APPROVED) {
            throw missing();
        }
        if (revision.getVisibility() == Visibility.GROUP && user == null) {
            throw missing();
        }
        return detail(post, revision, false);
    }

public PostDetailVO preview(AuthUser user, Long id) {
        PostEntity post = ownedOrAdmin(user, id);
        return detail(post, requireRevision(post.getCurrentRevisionId()), true);
    }

public PageResult<PostMineCardVO> mine(AuthUser user, int page, int size) {
        Page<PostEntity> result = postMapper.selectPage(Pages.of(page, size),
                new LambdaQueryWrapper<PostEntity>().eq(PostEntity::getAuthorId, user.id()).orderByDesc(PostEntity::getUpdatedAt));
        List<PostMineCardVO> cards = new ArrayList<>();
        for (PostEntity post : result.getRecords()) {
            PostRevisionEntity current = requireRevision(post.getCurrentRevisionId());
            cards.add(new PostMineCardVO(post.getId(), current.getTitle(), current.getStatus().name(), current.getVisibility().name(),
                    current.getReviewNote(), Boolean.TRUE.equals(post.getPublished()), post.getUpdatedAt()));
        }
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), cards);
    }

public PageResult<PostReviewCardVO> pending(int page, int size) {
        Page<PostRevisionEntity> result = revisionMapper.selectPage(Pages.of(page, size),
                new LambdaQueryWrapper<PostRevisionEntity>().eq(PostRevisionEntity::getStatus, RevisionStatus.PENDING)
                        .orderByAsc(PostRevisionEntity::getCreatedAt));
        List<PostReviewCardVO> cards = new ArrayList<>();
        for (PostRevisionEntity revision : result.getRecords()) {
            PostEntity post = postMapper.selectById(revision.getPostId());
            UserEntity author = post == null ? null : userMapper.selectById(post.getAuthorId());
            cards.add(new PostReviewCardVO(post == null ? null : post.getId(), revision.getId(), revision.getTitle(),
                    author == null ? "" : author.getDisplayName(), revision.getVisibility().name(), revision.getCreatedAt()));
        }
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), cards);
    }

@Transactional
    public PostDetailVO create(AuthUser author, PostDraftDTO draft) {
        PostRevisionEntity revision = new PostRevisionEntity();
        apply(revision, draft, author, false);
        revision.setStatus(RevisionStatus.DRAFT);
        revision.setCreatedAt(Texts.now());
        PostEntity post = new PostEntity();
        post.setAuthorId(author.id());
        post.setPublished(false);
        post.setCreatedAt(revision.getCreatedAt());
        post.setUpdatedAt(revision.getCreatedAt());
        postMapper.insert(post);
        revision.setPostId(post.getId());
        revisionMapper.insert(revision);
        post.setCurrentRevisionId(revision.getId());
        postMapper.updateById(post);
        saveExtras(revision, draft, author);
        return detail(post, revision, true);
    }

@Transactional
    public PostDetailVO update(AuthUser author, Long id, PostDraftDTO draft) {
        PostEntity post = owned(author, id);
        PostRevisionEntity current = requireRevision(post.getCurrentRevisionId());
        if (current.getStatus() == RevisionStatus.PENDING) {
            throw new ApiException(ErrorCode.CONFLICT, "文章正在审核，请先撤回");
        }
        PostRevisionEntity target = current;
        if (current.getStatus() == RevisionStatus.APPROVED) {
            target = copy(current);
            target.setStatus(RevisionStatus.DRAFT);
            target.setReviewNote(null);
            target.setReviewerId(null);
            target.setReviewedAt(null);
            target.setCreatedAt(Texts.now());
            revisionMapper.insert(target);
            fileService.copyLinks(FileService.POST_REVISION, current.getId(), target.getId());
            post.setCurrentRevisionId(target.getId());
        }
        apply(target, draft, author, false);
        target.setStatus(RevisionStatus.DRAFT);
        target.setReviewNote(null);
        revisionMapper.updateById(target);
        post.setUpdatedAt(Texts.now());
        postMapper.updateById(post);
        saveExtras(target, draft, author);
        return detail(post, target, true);
    }

@Transactional
    public PostDetailVO submit(AuthUser author, Long id) {
        PostEntity post = owned(author, id);
        PostRevisionEntity revision = requireRevision(post.getCurrentRevisionId());
        if (revision.getStatus() != RevisionStatus.DRAFT && revision.getStatus() != RevisionStatus.REJECTED) {
            throw new ApiException(ErrorCode.CONFLICT, "当前版本不能提交审核");
        }
        apply(revision, new PostDraftDTO(revision.getTitle(), revision.getSummary(), revision.getContentMd(), revision.getCategoryId(),
                revision.getVisibility(), tagLinkMapper.names(revision.getId()), null), author, true);
        revision.setStatus(RevisionStatus.PENDING);
        revision.setReviewNote(null);
        revisionMapper.updateById(revision);
        post.setUpdatedAt(Texts.now());
        postMapper.updateById(post);
        return detail(post, revision, true);
    }

@Transactional
    public PostDetailVO withdraw(AuthUser author, Long id) {
        PostEntity post = owned(author, id);
        PostRevisionEntity revision = requireRevision(post.getCurrentRevisionId());
        if (revision.getStatus() != RevisionStatus.PENDING) {
            throw new ApiException(ErrorCode.CONFLICT, "只有待审核版本可以撤回");
        }
        revision.setStatus(RevisionStatus.DRAFT);
        revisionMapper.updateById(revision);
        post.setUpdatedAt(Texts.now());
        postMapper.updateById(post);
        return detail(post, revision, true);
    }

@Transactional
    public void approve(AuthUser admin, Long id, Long revisionId) {
        PostEntity post = requirePost(id);
        PostRevisionEntity revision = requireRevision(post.getCurrentRevisionId());
        if (!revision.getId().equals(revisionId) || revision.getStatus() != RevisionStatus.PENDING) {
            throw new ApiException(ErrorCode.CONFLICT, "待审核版本已变化");
        }
        if (post.getPublishedRevisionId() != null && !post.getPublishedRevisionId().equals(revision.getId())) {
            PostRevisionEntity previous = revisionMapper.selectById(post.getPublishedRevisionId());
            if (previous != null && previous.getStatus() == RevisionStatus.APPROVED) {
                previous.setStatus(RevisionStatus.SUPERSEDED);
                revisionMapper.updateById(previous);
            }
        }
        revision.setStatus(RevisionStatus.APPROVED);
        revision.setReviewerId(admin.id());
        revision.setReviewedAt(Texts.now());
        revision.setReviewNote(null);
        revisionMapper.updateById(revision);
        post.setPublishedRevisionId(revision.getId());
        post.setPublished(true);
        if (post.getPublishedAt() == null) {
            post.setPublishedAt(revision.getReviewedAt());
        }
        post.setUpdatedAt(revision.getReviewedAt());
        postMapper.updateById(post);
        auditService.log(admin.id(), "APPROVE_POST", "POST", post.getId(), revision.getTitle());
    }

@Transactional
    public void reject(AuthUser admin, Long id, Long revisionId, String reason) {
        String note = Texts.blankToNull(reason);
        if (note == null || note.length() > 500) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "请填写退回原因");
        }
        PostEntity post = requirePost(id);
        PostRevisionEntity revision = requireRevision(post.getCurrentRevisionId());
        if (!revision.getId().equals(revisionId) || revision.getStatus() != RevisionStatus.PENDING) {
            throw new ApiException(ErrorCode.CONFLICT, "待审核版本已变化");
        }
        revision.setStatus(RevisionStatus.REJECTED);
        revision.setReviewNote(note);
        revision.setReviewerId(admin.id());
        revision.setReviewedAt(Texts.now());
        revisionMapper.updateById(revision);
        post.setUpdatedAt(revision.getReviewedAt());
        postMapper.updateById(post);
        auditService.log(admin.id(), "REJECT_POST", "POST", post.getId(), note);
    }

@Transactional
    public void setPublished(AuthUser admin, Long id, boolean published) {
        PostEntity post = requirePost(id);
        if (published && post.getPublishedRevisionId() == null) {
            throw new ApiException(ErrorCode.CONFLICT, "文章还没有审核通过的版本");
        }
        post.setPublished(published);
        post.setUpdatedAt(Texts.now());
        postMapper.updateById(post);
        auditService.log(admin.id(), published ? "PUBLISH_POST" : "UNPUBLISH_POST", "POST", post.getId(), null);
    }

private void apply(PostRevisionEntity revision, PostDraftDTO draft, AuthUser actor, boolean strict) {
        String title = Texts.blankToNull(draft.title());
        if (title == null || title.length() > 200) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "标题长度需为 1 到 200 字");
        }
        String summary = draft.summary() == null ? "" : draft.summary().trim();
        String content = draft.contentMd() == null ? "" : draft.contentMd();
        if (summary.length() > 500) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "摘要不能超过 500 字");
        }
        if (content.length() > 200_000) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "正文过长");
        }
        if (strict && (summary.isEmpty() || content.isBlank() || draft.categoryId() == null || draft.visibility() == null)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "提交审核前需要完整的摘要、正文、分类和可见范围");
        }
        if (draft.categoryId() != null && categoryMapper.selectById(draft.categoryId()) == null) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "分类不存在");
        }
        revision.setTitle(title);
        revision.setSummary(summary);
        revision.setContentMd(content);
        revision.setCategoryId(draft.categoryId());
        revision.setVisibility(draft.visibility() == null ? Visibility.PUBLIC : draft.visibility());
    }

private void saveExtras(PostRevisionEntity revision, PostDraftDTO draft, AuthUser actor) {
        replaceTags(revision.getId(), draft.tags());
        fileService.replaceLinks(FileService.POST_REVISION, revision.getId(), "INLINE", Texts.fileIds(revision.getContentMd()), actor);
        if (draft.attachmentIds() != null) {
            fileService.replaceLinks(FileService.POST_REVISION, revision.getId(), "ATTACHMENT", draft.attachmentIds(), actor);
        }
    }

private void replaceTags(Long revisionId, List<String> tags) {
        tagLinkMapper.deleteByRevision(revisionId);
        if (tags == null) {
            return;
        }
        LinkedHashSet<String> names = new LinkedHashSet<>();
        for (String tag : tags) {
            String name = Texts.blankToNull(tag);
            if (name == null) {
                continue;
            }
            if (name.length() > 32) {
                throw new ApiException(ErrorCode.VALIDATION_ERROR, "标签不能超过 32 字");
            }
            names.add(name);
        }
        if (names.size() > 8) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "标签最多 8 个");
        }
        for (String name : names) {
            TagEntity tag = tagMapper.selectOne(new LambdaQueryWrapper<TagEntity>().eq(TagEntity::getName, name));
            if (tag == null) {
                tag = new TagEntity();
                tag.setName(name);
                tagMapper.insert(tag);
            }
            tagLinkMapper.insertLink(revisionId, tag.getId());
        }
    }

private PostRevisionEntity copy(PostRevisionEntity source) {
        PostRevisionEntity copy = new PostRevisionEntity();
        copy.setPostId(source.getPostId());
        copy.setTitle(source.getTitle());
        copy.setSummary(source.getSummary());
        copy.setContentMd(source.getContentMd());
        copy.setCategoryId(source.getCategoryId());
        copy.setVisibility(source.getVisibility());
        return copy;
    }

private List<PostCardVO> cards(List<PostCardRow> rows) {
        List<PostCardVO> cards = new ArrayList<>();
        for (PostCardRow row : rows) {
            cards.add(new PostCardVO(row.getId(), row.getTitle(), row.getSummary(), row.getVisibility(), row.getAuthorName(),
                    row.getCategoryName(), tagLinkMapper.names(row.getRevisionId()), row.getPublishedAt()));
        }
        return cards;
    }

private PostDetailVO detail(PostEntity post, PostRevisionEntity revision, boolean includeReview) {
        UserEntity author = userMapper.selectById(post.getAuthorId());
        CategoryEntity category = revision.getCategoryId() == null ? null : categoryMapper.selectById(revision.getCategoryId());
        return new PostDetailVO(post.getId(), revision.getId(), revision.getTitle(), revision.getSummary(), revision.getContentMd(),
                revision.getVisibility().name(), revision.getStatus().name(), includeReview ? revision.getReviewNote() : null,
                author == null ? "" : author.getDisplayName(), author == null ? null : author.getId(),
                category == null ? null : category.getId(), category == null ? null : category.getName(),
                tagLinkMapper.names(revision.getId()),
                fileService.list(FileService.POST_REVISION, revision.getId(), "ATTACHMENT"),
                Boolean.TRUE.equals(post.getPublished()) && revision.getId().equals(post.getPublishedRevisionId()),
                post.getPublishedAt(), revision.getCreatedAt());
    }

private PostEntity owned(AuthUser user, Long id) {
        PostEntity post = requirePost(id);
        if (!post.getAuthorId().equals(user.id())) {
            throw new ApiException(ErrorCode.FORBIDDEN, "只能编辑自己的文章");
        }
        return post;
    }

private PostEntity ownedOrAdmin(AuthUser user, Long id) {
        PostEntity post = requirePost(id);
        if (!user.admin() && !post.getAuthorId().equals(user.id())) {
            throw new ApiException(ErrorCode.FORBIDDEN, "只能查看自己的草稿");
        }
        return post;
    }

private PostEntity requirePost(Long id) {
        PostEntity post = postMapper.selectById(id);
        if (post == null) {
            throw missing();
        }
        return post;
    }

private PostRevisionEntity requireRevision(Long id) {
        PostRevisionEntity revision = id == null ? null : revisionMapper.selectById(id);
        if (revision == null) {
            throw missing();
        }
        return revision;
    }

private static ApiException missing() {
        return new ApiException(ErrorCode.NOT_FOUND, "内容不存在或无权查看");
    }
}
