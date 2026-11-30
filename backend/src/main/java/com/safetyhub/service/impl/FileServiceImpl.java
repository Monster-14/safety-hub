package com.safetyhub.service.impl;

import com.safetyhub.service.FileService;
import com.safetyhub.pojo.vo.FileSummaryVO;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HexFormat;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.safetyhub.pojo.entity.TeamMemberEntity;
import com.safetyhub.mapper.TeamMemberMapper;
import com.safetyhub.exception.ApiException;
import com.safetyhub.exception.ErrorCode;
import com.safetyhub.common.RevisionStatus;
import com.safetyhub.common.Texts;
import com.safetyhub.common.Visibility;
import com.safetyhub.config.SafetyHubProperties;
import com.safetyhub.pojo.entity.PostEntity;
import com.safetyhub.mapper.PostMapper;
import com.safetyhub.pojo.entity.PostRevisionEntity;
import com.safetyhub.mapper.PostRevisionMapper;
import com.safetyhub.pojo.entity.ResourceEntity;
import com.safetyhub.mapper.ResourceMapper;
import com.safetyhub.pojo.entity.ResourceRevisionEntity;
import com.safetyhub.mapper.ResourceRevisionMapper;
import com.safetyhub.security.AuthUser;
import com.safetyhub.pojo.entity.FileAssetEntity;
import com.safetyhub.mapper.FileAssetMapper;
import com.safetyhub.pojo.entity.FileLinkEntity;
import com.safetyhub.mapper.FileLinkMapper;
import com.safetyhub.storage.FileTypes;
import com.safetyhub.storage.LocalFileStorage;


@Service
public class FileServiceImpl implements FileService {
private final FileAssetMapper assetMapper;

private final FileLinkMapper linkMapper;

private final LocalFileStorage storage;

private final SafetyHubProperties properties;

private final PostMapper postMapper;

private final PostRevisionMapper postRevisionMapper;

private final ResourceMapper resourceMapper;

private final ResourceRevisionMapper resourceRevisionMapper;

private final TeamMemberMapper teamMemberMapper;

public FileServiceImpl(FileAssetMapper assetMapper, FileLinkMapper linkMapper, LocalFileStorage storage,
                       SafetyHubProperties properties, PostMapper postMapper, PostRevisionMapper postRevisionMapper,
                       ResourceMapper resourceMapper, ResourceRevisionMapper resourceRevisionMapper,
                       TeamMemberMapper teamMemberMapper) {
        this.assetMapper = assetMapper;
        this.linkMapper = linkMapper;
        this.storage = storage;
        this.properties = properties;
        this.postMapper = postMapper;
        this.postRevisionMapper = postRevisionMapper;
        this.resourceMapper = resourceMapper;
        this.resourceRevisionMapper = resourceRevisionMapper;
        this.teamMemberMapper = teamMemberMapper;
    }

@Transactional
    public FileAssetEntity store(MultipartFile file, AuthUser actor) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "请选择文件");
        }
        if (file.getSize() > properties.getStorage().getMaxBytes()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "文件超过大小限制");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException exception) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "无法读取上传文件");
        }
        if (bytes.length > properties.getStorage().getMaxBytes()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "文件超过大小限制");
        }
        String extension = FileTypes.extension(file.getOriginalFilename());
        String contentType = FileTypes.detect(extension, bytes);
        String key = storage.newKey();
        try {
            storage.write(key, bytes);
        } catch (IOException exception) {
            throw new ApiException(ErrorCode.INTERNAL_ERROR, "文件保存失败");
        }
        FileAssetEntity asset = new FileAssetEntity();
        asset.setStorageKey(key);
        asset.setOriginalName(FileTypes.safeName(file.getOriginalFilename()));
        asset.setContentType(contentType);
        asset.setExtension(extension);
        asset.setSizeBytes((long) bytes.length);
        asset.setChecksumSha256(sha256(bytes));
        asset.setUploaderId(actor.id());
        asset.setCreatedAt(Texts.now());
        assetMapper.insert(asset);
        return asset;
    }

public StoredFile open(Long id, AuthUser user) {
        FileAssetEntity asset = assetMapper.selectById(id);
        if (asset == null || !canRead(asset, user)) {
            throw new ApiException(ErrorCode.NOT_FOUND, "文件不存在或无权查看");
        }
        try {
            return new StoredFile(asset, storage.read(asset.getStorageKey()));
        } catch (IOException exception) {
            throw new ApiException(ErrorCode.NOT_FOUND, "文件不存在或无权查看");
        }
    }

@Transactional
    public void replaceLinks(String ownerType, Long ownerId, String purpose, Collection<Long> fileIds, AuthUser actor) {
        linkMapper.delete(new LambdaQueryWrapper<FileLinkEntity>()
                .eq(FileLinkEntity::getOwnerType, ownerType)
                .eq(FileLinkEntity::getOwnerId, ownerId)
                .eq(FileLinkEntity::getPurpose, purpose));
        if (fileIds == null) {
            return;
        }
        for (Long fileId : fileIds) {
            if (fileId == null) {
                continue;
            }
            FileAssetEntity asset = assetMapper.selectById(fileId);
            if (asset == null) {
                throw new ApiException(ErrorCode.VALIDATION_ERROR, "附件不存在");
            }
            if (!actor.admin() && !actor.id().equals(asset.getUploaderId())) {
                throw new ApiException(ErrorCode.FORBIDDEN, "不能引用其他人的文件");
            }
            FileLinkEntity link = new FileLinkEntity();
            link.setFileId(fileId);
            link.setOwnerType(ownerType);
            link.setOwnerId(ownerId);
            link.setPurpose(purpose);
            link.setCreatedAt(Texts.now());
            linkMapper.insert(link);
        }
    }

@Transactional
    public void copyLinks(String ownerType, Long fromOwnerId, Long toOwnerId) {
        List<FileLinkEntity> links = linkMapper.selectList(new LambdaQueryWrapper<FileLinkEntity>()
                .eq(FileLinkEntity::getOwnerType, ownerType)
                .eq(FileLinkEntity::getOwnerId, fromOwnerId));
        for (FileLinkEntity link : links) {
            FileLinkEntity copy = new FileLinkEntity();
            copy.setFileId(link.getFileId());
            copy.setOwnerType(ownerType);
            copy.setOwnerId(toOwnerId);
            copy.setPurpose(link.getPurpose());
            copy.setCreatedAt(Texts.now());
            linkMapper.insert(copy);
        }
    }

public List<FileSummaryVO> list(String ownerType, Long ownerId, String purpose) {
        List<FileLinkEntity> links = linkMapper.selectList(new LambdaQueryWrapper<FileLinkEntity>()
                .eq(FileLinkEntity::getOwnerType, ownerType)
                .eq(FileLinkEntity::getOwnerId, ownerId)
                .eq(purpose != null, FileLinkEntity::getPurpose, purpose));
        List<FileSummaryVO> result = new ArrayList<>();
        for (FileLinkEntity link : links) {
            FileAssetEntity asset = assetMapper.selectById(link.getFileId());
            if (asset != null) {
                result.add(summary(asset, link.getPurpose()));
            }
        }
        return result;
    }

public FileSummaryVO summary(FileAssetEntity asset, String purpose) {
        return new FileSummaryVO(asset.getId(), asset.getOriginalName(), asset.getContentType(), asset.getSizeBytes(), purpose);
    }

private boolean canRead(FileAssetEntity file, AuthUser user) {
        List<FileLinkEntity> links = linkMapper.selectList(new LambdaQueryWrapper<FileLinkEntity>().eq(FileLinkEntity::getFileId, file.getId()));
        if (links.isEmpty()) {
            return user != null && (user.admin() || user.id().equals(file.getUploaderId()));
        }
        for (FileLinkEntity link : links) {
            if (allows(link, user)) {
                return true;
            }
        }
        return false;
    }

private boolean allows(FileLinkEntity link, AuthUser user) {
        return switch (link.getOwnerType()) {
            case POST_REVISION -> allowsPost(link.getOwnerId(), user);
            case RESOURCE_REVISION -> allowsResource(link.getOwnerId(), user);
            case TEAM_MEMBER -> allowsMember(link.getOwnerId(), user);
            default -> false;
        };
    }

private boolean allowsPost(Long revisionId, AuthUser user) {
        PostRevisionEntity revision = postRevisionMapper.selectById(revisionId);
        if (revision == null) {
            return false;
        }
        PostEntity post = postMapper.selectById(revision.getPostId());
        if (post == null) {
            return false;
        }
        boolean owner = user != null && (user.admin() || user.id().equals(post.getAuthorId()));
        if (revision.getStatus() != RevisionStatus.APPROVED || !Boolean.TRUE.equals(post.getPublished())
                || !revision.getId().equals(post.getPublishedRevisionId())) {
            return owner;
        }
        if (revision.getVisibility() == Visibility.PUBLIC) {
            return true;
        }
        return user != null;
    }

private boolean allowsResource(Long revisionId, AuthUser user) {
        ResourceRevisionEntity revision = resourceRevisionMapper.selectById(revisionId);
        if (revision == null) {
            return false;
        }
        ResourceEntity resource = resourceMapper.selectById(revision.getResourceId());
        if (resource == null) {
            return false;
        }
        boolean owner = user != null && (user.admin() || user.id().equals(resource.getAuthorId()));
        if (revision.getStatus() != RevisionStatus.APPROVED || !Boolean.TRUE.equals(resource.getPublished())
                || !revision.getId().equals(resource.getPublishedRevisionId())) {
            return owner;
        }
        if (revision.getVisibility() == Visibility.PUBLIC) {
            return true;
        }
        return user != null;
    }

private boolean allowsMember(Long memberId, AuthUser user) {
        TeamMemberEntity member = teamMemberMapper.selectById(memberId);
        if (member == null) {
            return false;
        }
        if (Boolean.TRUE.equals(member.getPublished())) {
            return true;
        }
        return user != null && user.admin();
    }

private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (Exception exception) {
            throw new ApiException(ErrorCode.INTERNAL_ERROR, "无法计算文件校验值");
        }
    }
}
