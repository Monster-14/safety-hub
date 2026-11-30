package com.safetyhub.service.impl;

import com.safetyhub.service.ResourceService;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.safetyhub.service.AuditService;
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
import com.safetyhub.pojo.dto.ResourceDraftDTO;
import com.safetyhub.pojo.query.ResourceCardRow;
import com.safetyhub.pojo.vo.FileSummaryVO;
import com.safetyhub.pojo.vo.ResourceCardVO;
import com.safetyhub.pojo.vo.ResourceDetailVO;
import com.safetyhub.pojo.vo.ResourceMineCardVO;
import com.safetyhub.pojo.vo.ResourceReviewCardVO;
import com.safetyhub.common.ResourceCategory;
import com.safetyhub.pojo.entity.ResourceEntity;
import com.safetyhub.mapper.ResourceMapper;
import com.safetyhub.mapper.ResourceQueryMapper;
import com.safetyhub.pojo.entity.ResourceRevisionEntity;
import com.safetyhub.mapper.ResourceRevisionMapper;


@Service
public class ResourceServiceImpl implements ResourceService {
private final ResourceMapper resourceMapper;

private final ResourceRevisionMapper revisionMapper;

private final ResourceQueryMapper queryMapper;

private final UserMapper userMapper;

private final FileService fileService;

private final AuditService auditService;

public ResourceServiceImpl(ResourceMapper resourceMapper, ResourceRevisionMapper revisionMapper, ResourceQueryMapper queryMapper,
                           UserMapper userMapper, FileService fileService, AuditService auditService) {
        this.resourceMapper = resourceMapper;
        this.revisionMapper = revisionMapper;
        this.queryMapper = queryMapper;
        this.userMapper = userMapper;
        this.fileService = fileService;
        this.auditService = auditService;
    }

public PageResult<ResourceCardVO> published(AuthUser user, int page, int size, String keyword, String category) {
        Page<ResourceCardRow> result = (Page<ResourceCardRow>) queryMapper.searchPublished(Pages.of(page, size), user != null,
                Texts.like(keyword), Texts.blankToNull(category));
        List<ResourceCardVO> cards = new ArrayList<>();
        for (ResourceCardRow row : result.getRecords()) {
            cards.add(new ResourceCardVO(row.getId(), row.getName(), row.getSummary(), row.getCategory(), row.getVersionLabel(),
                    row.getPlatform(), row.getVisibility(), row.getPublishedAt(), row.getAuthorName()));
        }
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), cards);
    }

public ResourceDetailVO publishedDetail(AuthUser user, Long id) {
        ResourceEntity resource = resourceMapper.selectById(id);
        if (resource == null || !Boolean.TRUE.equals(resource.getPublished()) || resource.getPublishedRevisionId() == null) {
            throw missing();
        }
        ResourceRevisionEntity revision = revisionMapper.selectById(resource.getPublishedRevisionId());
        if (revision == null || revision.getStatus() != RevisionStatus.APPROVED) {
            throw missing();
        }
        if (revision.getVisibility() == Visibility.GROUP && user == null) {
            throw missing();
        }
        return detail(resource, revision, false);
    }

public ResourceDetailVO preview(AuthUser user, Long id) {
        ResourceEntity resource = ownedOrAdmin(user, id);
        return detail(resource, requireRevision(resource.getCurrentRevisionId()), true);
    }

public PageResult<ResourceMineCardVO> mine(AuthUser user, int page, int size) {
        Page<ResourceEntity> result = resourceMapper.selectPage(Pages.of(page, size),
                new LambdaQueryWrapper<ResourceEntity>().eq(ResourceEntity::getAuthorId, user.id()).orderByDesc(ResourceEntity::getUpdatedAt));
        List<ResourceMineCardVO> cards = new ArrayList<>();
        for (ResourceEntity resource : result.getRecords()) {
            ResourceRevisionEntity current = requireRevision(resource.getCurrentRevisionId());
            cards.add(new ResourceMineCardVO(resource.getId(), current.getName(), current.getStatus().name(), current.getVisibility().name(),
                    current.getReviewNote(), Boolean.TRUE.equals(resource.getPublished()), resource.getUpdatedAt()));
        }
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), cards);
    }

public PageResult<ResourceReviewCardVO> pending(int page, int size) {
        Page<ResourceRevisionEntity> result = revisionMapper.selectPage(Pages.of(page, size),
                new LambdaQueryWrapper<ResourceRevisionEntity>().eq(ResourceRevisionEntity::getStatus, RevisionStatus.PENDING)
                        .orderByAsc(ResourceRevisionEntity::getCreatedAt));
        List<ResourceReviewCardVO> cards = new ArrayList<>();
        for (ResourceRevisionEntity revision : result.getRecords()) {
            ResourceEntity resource = resourceMapper.selectById(revision.getResourceId());
            UserEntity author = resource == null ? null : userMapper.selectById(resource.getAuthorId());
            cards.add(new ResourceReviewCardVO(resource == null ? null : resource.getId(), revision.getId(), revision.getName(),
                    author == null ? "" : author.getDisplayName(), revision.getCreatedAt()));
        }
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), cards);
    }

@Transactional
    public ResourceDetailVO create(AuthUser author, ResourceDraftDTO draft) {
        ResourceRevisionEntity revision = new ResourceRevisionEntity();
        apply(revision, draft, false);
        revision.setStatus(RevisionStatus.DRAFT);
        revision.setCreatedAt(Texts.now());
        ResourceEntity resource = new ResourceEntity();
        resource.setAuthorId(author.id());
        resource.setPublished(false);
        resource.setCreatedAt(revision.getCreatedAt());
        resource.setUpdatedAt(revision.getCreatedAt());
        resourceMapper.insert(resource);
        revision.setResourceId(resource.getId());
        revisionMapper.insert(revision);
        resource.setCurrentRevisionId(revision.getId());
        resourceMapper.updateById(resource);
        saveFile(revision, draft.fileId(), author);
        return detail(resource, revision, true);
    }

@Transactional
    public ResourceDetailVO update(AuthUser author, Long id, ResourceDraftDTO draft) {
        ResourceEntity resource = owned(author, id);
        ResourceRevisionEntity current = requireRevision(resource.getCurrentRevisionId());
        if (current.getStatus() == RevisionStatus.PENDING) {
            throw new ApiException(ErrorCode.CONFLICT, "资源正在审核，请先撤回");
        }
        ResourceRevisionEntity target = current;
        if (current.getStatus() == RevisionStatus.APPROVED) {
            target = copy(current);
            target.setStatus(RevisionStatus.DRAFT);
            target.setReviewNote(null);
            target.setReviewerId(null);
            target.setReviewedAt(null);
            target.setCreatedAt(Texts.now());
            revisionMapper.insert(target);
            fileService.copyLinks(FileService.RESOURCE_REVISION, current.getId(), target.getId());
            resource.setCurrentRevisionId(target.getId());
        }
        apply(target, draft, false);
        target.setStatus(RevisionStatus.DRAFT);
        target.setReviewNote(null);
        revisionMapper.updateById(target);
        resource.setUpdatedAt(Texts.now());
        resourceMapper.updateById(resource);
        if (draft.fileId() != null || draft.clearFile()) {
            fileService.replaceLinks(FileService.RESOURCE_REVISION, target.getId(), "DOWNLOAD",
                    draft.clearFile() || draft.fileId() == null ? List.of() : List.of(draft.fileId()), author);
        }
        fileService.replaceLinks(FileService.RESOURCE_REVISION, target.getId(), "INLINE", Texts.fileIds(target.getDescriptionMd()), author);
        return detail(resource, target, true);
    }

@Transactional
    public ResourceDetailVO submit(AuthUser author, Long id) {
        ResourceEntity resource = owned(author, id);
        ResourceRevisionEntity revision = requireRevision(resource.getCurrentRevisionId());
        if (revision.getStatus() != RevisionStatus.DRAFT && revision.getStatus() != RevisionStatus.REJECTED) {
            throw new ApiException(ErrorCode.CONFLICT, "当前版本不能提交审核");
        }
        List<FileSummaryVO> files = fileService.list(FileService.RESOURCE_REVISION, revision.getId(), "DOWNLOAD");
        if (Texts.blankToNull(revision.getExternalUrl()) == null && files.isEmpty()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "请提供官方链接或上传附件");
        }
        if (revision.getSummary() == null || revision.getSummary().isBlank() || revision.getDescriptionMd() == null || revision.getDescriptionMd().isBlank()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "提交审核前需要填写简介和说明");
        }
        revision.setStatus(RevisionStatus.PENDING);
        revision.setReviewNote(null);
        revisionMapper.updateById(revision);
        resource.setUpdatedAt(Texts.now());
        resourceMapper.updateById(resource);
        return detail(resource, revision, true);
    }

@Transactional
    public ResourceDetailVO withdraw(AuthUser author, Long id) {
        ResourceEntity resource = owned(author, id);
        ResourceRevisionEntity revision = requireRevision(resource.getCurrentRevisionId());
        if (revision.getStatus() != RevisionStatus.PENDING) {
            throw new ApiException(ErrorCode.CONFLICT, "只有待审核版本可以撤回");
        }
        revision.setStatus(RevisionStatus.DRAFT);
        revisionMapper.updateById(revision);
        resource.setUpdatedAt(Texts.now());
        resourceMapper.updateById(resource);
        return detail(resource, revision, true);
    }

@Transactional
    public void approve(AuthUser admin, Long id, Long revisionId) {
        ResourceEntity resource = requireResource(id);
        ResourceRevisionEntity revision = requireRevision(resource.getCurrentRevisionId());
        if (!revision.getId().equals(revisionId) || revision.getStatus() != RevisionStatus.PENDING) {
            throw new ApiException(ErrorCode.CONFLICT, "待审核版本已变化");
        }
        if (resource.getPublishedRevisionId() != null && !resource.getPublishedRevisionId().equals(revision.getId())) {
            ResourceRevisionEntity previous = revisionMapper.selectById(resource.getPublishedRevisionId());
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
        resource.setPublishedRevisionId(revision.getId());
        resource.setPublished(true);
        if (resource.getPublishedAt() == null) {
            resource.setPublishedAt(revision.getReviewedAt());
        }
        resource.setUpdatedAt(revision.getReviewedAt());
        resourceMapper.updateById(resource);
        auditService.log(admin.id(), "APPROVE_RESOURCE", "RESOURCE", resource.getId(), revision.getName());
    }

@Transactional
    public void reject(AuthUser admin, Long id, Long revisionId, String reason) {
        String note = Texts.blankToNull(reason);
        if (note == null || note.length() > 500) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "请填写退回原因");
        }
        ResourceEntity resource = requireResource(id);
        ResourceRevisionEntity revision = requireRevision(resource.getCurrentRevisionId());
        if (!revision.getId().equals(revisionId) || revision.getStatus() != RevisionStatus.PENDING) {
            throw new ApiException(ErrorCode.CONFLICT, "待审核版本已变化");
        }
        revision.setStatus(RevisionStatus.REJECTED);
        revision.setReviewNote(note);
        revision.setReviewerId(admin.id());
        revision.setReviewedAt(Texts.now());
        revisionMapper.updateById(revision);
        resource.setUpdatedAt(revision.getReviewedAt());
        resourceMapper.updateById(resource);
        auditService.log(admin.id(), "REJECT_RESOURCE", "RESOURCE", resource.getId(), note);
    }

@Transactional
    public void setPublished(AuthUser admin, Long id, boolean published) {
        ResourceEntity resource = requireResource(id);
        if (published && resource.getPublishedRevisionId() == null) {
            throw new ApiException(ErrorCode.CONFLICT, "资源还没有审核通过的版本");
        }
        resource.setPublished(published);
        resource.setUpdatedAt(Texts.now());
        resourceMapper.updateById(resource);
        auditService.log(admin.id(), published ? "PUBLISH_RESOURCE" : "UNPUBLISH_RESOURCE", "RESOURCE", resource.getId(), null);
    }

private void apply(ResourceRevisionEntity revision, ResourceDraftDTO draft, boolean strict) {
        String name = Texts.blankToNull(draft.name());
        if (name == null || name.length() > 200) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "名称长度需为 1 到 200 字");
        }
        String category = Texts.blankToNull(draft.category());
        if (category != null) {
            try {
                ResourceCategory.valueOf(category);
            } catch (IllegalArgumentException exception) {
                throw new ApiException(ErrorCode.VALIDATION_ERROR, "资源分类不正确");
            }
        } else if (strict) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "请选择资源分类");
        }
        String url = Texts.blankToNull(draft.externalUrl());
        if (url != null && !(url.startsWith("https://") || url.startsWith("http://"))) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "链接需要以 http:// 或 https:// 开头");
        }
        String summary = draft.summary() == null ? "" : draft.summary().trim();
        String description = draft.descriptionMd() == null ? "" : draft.descriptionMd();
        if (summary.length() > 500 || description.length() > 200_000) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "简介或说明过长");
        }
        revision.setName(name);
        revision.setSummary(summary);
        revision.setCategory(category == null ? ResourceCategory.SOFTWARE.name() : category);
        revision.setVersionLabel(limit(draft.versionLabel(), 64));
        revision.setPlatform(limit(draft.platform(), 64));
        revision.setSourceNote(limit(draft.sourceNote(), 500));
        revision.setDescriptionMd(description);
        revision.setExternalUrl(url);
        revision.setVisibility(draft.visibility() == null ? Visibility.PUBLIC : draft.visibility());
    }

private void saveFile(ResourceRevisionEntity revision, Long fileId, AuthUser actor) {
        fileService.replaceLinks(FileService.RESOURCE_REVISION, revision.getId(), "DOWNLOAD",
                fileId == null ? List.of() : List.of(fileId), actor);
        fileService.replaceLinks(FileService.RESOURCE_REVISION, revision.getId(), "INLINE", Texts.fileIds(revision.getDescriptionMd()), actor);
    }

private ResourceRevisionEntity copy(ResourceRevisionEntity source) {
        ResourceRevisionEntity copy = new ResourceRevisionEntity();
        copy.setResourceId(source.getResourceId());
        copy.setName(source.getName());
        copy.setSummary(source.getSummary());
        copy.setCategory(source.getCategory());
        copy.setVersionLabel(source.getVersionLabel());
        copy.setPlatform(source.getPlatform());
        copy.setSourceNote(source.getSourceNote());
        copy.setDescriptionMd(source.getDescriptionMd());
        copy.setExternalUrl(source.getExternalUrl());
        copy.setVisibility(source.getVisibility());
        return copy;
    }

private ResourceDetailVO detail(ResourceEntity resource, ResourceRevisionEntity revision, boolean includeReview) {
        UserEntity author = userMapper.selectById(resource.getAuthorId());
        List<FileSummaryVO> files = fileService.list(FileService.RESOURCE_REVISION, revision.getId(), "DOWNLOAD");
        return new ResourceDetailVO(resource.getId(), revision.getId(), revision.getName(), revision.getSummary(), revision.getCategory(),
                revision.getVersionLabel(), revision.getPlatform(), revision.getSourceNote(), revision.getDescriptionMd(),
                revision.getExternalUrl(), revision.getVisibility().name(), revision.getStatus().name(),
                includeReview ? revision.getReviewNote() : null, author == null ? "" : author.getDisplayName(),
                author == null ? null : author.getId(), files.isEmpty() ? null : files.get(0),
                Boolean.TRUE.equals(resource.getPublished()) && revision.getId().equals(resource.getPublishedRevisionId()),
                resource.getPublishedAt());
    }

private ResourceEntity owned(AuthUser user, Long id) {
        ResourceEntity resource = requireResource(id);
        if (!resource.getAuthorId().equals(user.id())) {
            throw new ApiException(ErrorCode.FORBIDDEN, "只能编辑自己的资源");
        }
        return resource;
    }

private ResourceEntity ownedOrAdmin(AuthUser user, Long id) {
        ResourceEntity resource = requireResource(id);
        if (!user.admin() && !resource.getAuthorId().equals(user.id())) {
            throw new ApiException(ErrorCode.FORBIDDEN, "只能查看自己的草稿");
        }
        return resource;
    }

private ResourceEntity requireResource(Long id) {
        ResourceEntity resource = resourceMapper.selectById(id);
        if (resource == null) {
            throw missing();
        }
        return resource;
    }

private ResourceRevisionEntity requireRevision(Long id) {
        ResourceRevisionEntity revision = id == null ? null : revisionMapper.selectById(id);
        if (revision == null) {
            throw missing();
        }
        return revision;
    }

private static String limit(String value, int max) {
        String text = Texts.blankToNull(value);
        if (text != null && text.length() > max) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "字段过长");
        }
        return text;
    }

private static ApiException missing() {
        return new ApiException(ErrorCode.NOT_FOUND, "内容不存在或无权查看");
    }
}
