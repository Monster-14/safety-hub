package com.safetyhub.service;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.safetyhub.common.Role;
import com.safetyhub.common.Visibility;
import com.safetyhub.exception.ApiException;
import com.safetyhub.mapper.UserMapper;
import com.safetyhub.pojo.dto.PostDraftDTO;
import com.safetyhub.pojo.entity.UserEntity;
import com.safetyhub.security.AuthUser;

@SpringBootTest
@ActiveProfiles("test")
@Tag("integration")
@Transactional
class MemberArticleVisibilityTest {
    @TempDir static Path storage;
    @DynamicPropertySource
    static void configureStorage(DynamicPropertyRegistry registry) {
        registry.add("safetyhub.storage.location", storage::toString);
    }

    @Autowired UserMapper users;
    @Autowired UserService accounts;
    @Autowired PostService posts;
    @Autowired FileService files;
    @Autowired CatalogService catalog;

    @Test
    void approvedMemberArticleAndItsAttachmentRequireMembership() throws Exception {
        var owner = users.selectList(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getRole, Role.ADMIN)).get(0);
        var admin = new AuthUser(owner.getId(), owner.getUsername(), owner.getDisplayName(), Role.ADMIN);
        var memberAccount = accounts.create(admin, "reader_" + UUID.randomUUID().toString().substring(0, 8),
                UUID.randomUUID().toString(), "测试读者", Role.MEMBER);
        var reader = new AuthUser(memberAccount.id(), memberAccount.username(), memberAccount.displayName(), Role.MEMBER);
        var bytes = "private notes".getBytes(StandardCharsets.UTF_8);
        var attachment = files.store(new MockMultipartFile("file", "notes.txt", "text/plain", bytes), admin);
        var title = "成员阅读权限测试 " + UUID.randomUUID();
        var draft = posts.create(admin, new PostDraftDTO(title, "摘要", "正文",
                catalog.categories().get(0).id(), Visibility.GROUP, List.of(), List.of(attachment.getId())));
        posts.submit(admin, draft.id());
        posts.approve(admin, draft.id(), draft.revisionId());

        assertEquals(0, posts.published(null, 1, 20, title, null, null).total());
        assertThrows(ApiException.class, () -> posts.publishedDetail(null, draft.id()));
        assertThrows(ApiException.class, () -> files.open(attachment.getId(), null));
        assertEquals(1, posts.published(reader, 1, 20, title, null, null).total());
        assertEquals("正文", posts.publishedDetail(reader, draft.id()).contentMd());
        try (var stream = files.open(attachment.getId(), reader).stream()) {
            assertArrayEquals(bytes, stream.readAllBytes());
        }
    }
}
