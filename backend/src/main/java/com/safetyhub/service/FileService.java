package com.safetyhub.service;

import java.io.InputStream;
import java.util.Collection;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.safetyhub.pojo.entity.FileAssetEntity;
import com.safetyhub.security.AuthUser;
import com.safetyhub.pojo.vo.FileSummaryVO;

public interface FileService {
    String POST_REVISION = "POST_REVISION";
    String RESOURCE_REVISION = "RESOURCE_REVISION";
    String TEAM_MEMBER = "TEAM_MEMBER";

    FileAssetEntity store(MultipartFile file, AuthUser actor);

    StoredFile open(Long id, AuthUser user);

    void replaceLinks(String ownerType, Long ownerId, String purpose, Collection<Long> fileIds, AuthUser actor);

    void copyLinks(String ownerType, Long fromOwnerId, Long toOwnerId);

    List<FileSummaryVO> list(String ownerType, Long ownerId, String purpose);

    FileSummaryVO summary(FileAssetEntity asset, String purpose);

    record StoredFile(FileAssetEntity asset, InputStream stream) {
    }
}
