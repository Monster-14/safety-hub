package com.safetyhub.service.impl;

import com.safetyhub.service.CatalogService;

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
import com.safetyhub.common.Texts;
import com.safetyhub.common.Visibility;
import com.safetyhub.service.FileService;
import com.safetyhub.pojo.entity.PostEntity;
import com.safetyhub.mapper.PostMapper;
import com.safetyhub.pojo.entity.PostRevisionEntity;
import com.safetyhub.mapper.PostRevisionMapper;
import com.safetyhub.service.PostService;
import com.safetyhub.pojo.entity.UserEntity;
import com.safetyhub.mapper.UserMapper;
import com.safetyhub.pojo.dto.DirectionDTO;
import com.safetyhub.pojo.dto.MemberDTO;
import com.safetyhub.pojo.dto.ProjectDTO;
import com.safetyhub.pojo.dto.PublicationDTO;
import com.safetyhub.pojo.query.ResourceCardRow;
import com.safetyhub.pojo.vo.CategoryVO;
import com.safetyhub.pojo.vo.DirectionAdminVO;
import com.safetyhub.pojo.vo.DirectionVO;
import com.safetyhub.pojo.vo.HomeVO;
import com.safetyhub.pojo.vo.MemberAdminVO;
import com.safetyhub.pojo.vo.MemberVO;
import com.safetyhub.pojo.vo.PostCardVO;
import com.safetyhub.pojo.vo.ProjectVO;
import com.safetyhub.pojo.vo.PublicationVO;
import com.safetyhub.pojo.vo.ResourceCardVO;
import com.safetyhub.pojo.vo.TagVO;
import com.safetyhub.pojo.vo.TeamVO;
import com.safetyhub.mapper.ResourceQueryMapper;
import com.safetyhub.security.AuthUser;
import com.safetyhub.pojo.entity.CategoryEntity;
import com.safetyhub.mapper.CategoryMapper;
import com.safetyhub.pojo.entity.DirectionEntity;
import com.safetyhub.mapper.DirectionMapper;
import com.safetyhub.pojo.entity.HomeFeatureEntity;
import com.safetyhub.mapper.HomeFeatureMapper;
import com.safetyhub.pojo.entity.HomeSettingsEntity;
import com.safetyhub.mapper.HomeSettingsMapper;
import com.safetyhub.pojo.entity.ProjectEntity;
import com.safetyhub.mapper.ProjectMapper;
import com.safetyhub.pojo.entity.PublicationEntity;
import com.safetyhub.mapper.PublicationMapper;
import com.safetyhub.pojo.entity.TagEntity;
import com.safetyhub.mapper.TagMapper;
import com.safetyhub.pojo.entity.TeamMemberEntity;
import com.safetyhub.mapper.TeamMemberMapper;


@Service
public class CatalogServiceImpl implements CatalogService {
private final DirectionMapper directionMapper;

private final ProjectMapper projectMapper;

private final TeamMemberMapper teamMemberMapper;

private final PublicationMapper publicationMapper;

private final CategoryMapper categoryMapper;

private final TagMapper tagMapper;

private final HomeSettingsMapper homeSettingsMapper;

private final HomeFeatureMapper homeFeatureMapper;

private final PostMapper postMapper;

private final PostRevisionMapper postRevisionMapper;

private final PostService postService;

private final UserMapper userMapper;

private final ResourceQueryMapper resourceQueryMapper;

private final FileService fileService;

private final AuditService auditService;

public CatalogServiceImpl(DirectionMapper directionMapper, ProjectMapper projectMapper, TeamMemberMapper teamMemberMapper,
                          PublicationMapper publicationMapper, CategoryMapper categoryMapper, TagMapper tagMapper,
                          HomeSettingsMapper homeSettingsMapper, HomeFeatureMapper homeFeatureMapper,
                          PostMapper postMapper, PostRevisionMapper postRevisionMapper, PostService postService,
                          UserMapper userMapper, ResourceQueryMapper resourceQueryMapper, FileService fileService,
                          AuditService auditService) {
        this.directionMapper = directionMapper;
        this.projectMapper = projectMapper;
        this.teamMemberMapper = teamMemberMapper;
        this.publicationMapper = publicationMapper;
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
        this.homeSettingsMapper = homeSettingsMapper;
        this.homeFeatureMapper = homeFeatureMapper;
        this.postMapper = postMapper;
        this.postRevisionMapper = postRevisionMapper;
        this.postService = postService;
        this.userMapper = userMapper;
        this.resourceQueryMapper = resourceQueryMapper;
        this.fileService = fileService;
        this.auditService = auditService;
    }

public HomeVO home(AuthUser user) {
        HomeSettingsEntity settings = homeSettingsMapper.selectById(1);
        List<DirectionVO> directions = directions(true);
        TeamMemberEntity advisor = teamMemberMapper.selectOne(new LambdaQueryWrapper<TeamMemberEntity>()
                .eq(TeamMemberEntity::getGroupType, "ADVISOR")
                .eq(TeamMemberEntity::getPublished, true)
                .orderByAsc(TeamMemberEntity::getSortOrder)
                .last("LIMIT 1"));
        List<PostCardVO> latest = postService.published(null, 1, 4, null, null, null).records();
        List<PostCardVO> featured = featuredPosts();
        Page<ResourceCardRow> resources = (Page<ResourceCardRow>) resourceQueryMapper.searchPublished(Pages.of(1, 3), user != null, null, null);
        List<ResourceCardVO> resourceCards = resources.getRecords().stream().map(CatalogServiceImpl::resourceCard).toList();
        return new HomeVO(settings == null ? "" : settings.getIntro(), settings == null ? "" : settings.getFooterNote(),
                directions, advisor == null ? null : memberView(advisor), featured, latest, featuredPublications(true),
                resourceCards);
    }

public List<DirectionVO> directions(boolean publishedOnly) {
        List<DirectionEntity> rows = directionMapper.selectList(new LambdaQueryWrapper<DirectionEntity>()
                .eq(publishedOnly, DirectionEntity::getPublished, true)
                .orderByAsc(DirectionEntity::getSortOrder));
        return rows.stream().map(row -> directionView(row, false)).toList();
    }

public DirectionVO direction(String code, boolean includeUnpublished) {
        DirectionEntity row = directionMapper.selectOne(new LambdaQueryWrapper<DirectionEntity>().eq(DirectionEntity::getCode, code));
        if (row == null || (!includeUnpublished && !Boolean.TRUE.equals(row.getPublished()))) {
            throw new ApiException(ErrorCode.NOT_FOUND, "研究方向不存在");
        }
        return directionView(row, true);
    }

public TeamVO team(boolean publishedOnly) {
        List<TeamMemberEntity> rows = teamMemberMapper.selectList(new LambdaQueryWrapper<TeamMemberEntity>()
                .eq(publishedOnly, TeamMemberEntity::getPublished, true)
                .orderByAsc(TeamMemberEntity::getSortOrder).orderByAsc(TeamMemberEntity::getId));
        List<MemberVO> advisor = new ArrayList<>();
        List<MemberVO> current = new ArrayList<>();
        List<MemberVO> alumni = new ArrayList<>();
        for (TeamMemberEntity row : rows) {
            MemberVO view = memberView(row);
            switch (row.getGroupType()) {
                case "ADVISOR" -> advisor.add(view);
                case "ALUMNI" -> alumni.add(view);
                default -> current.add(view);
            }
        }
        return new TeamVO(advisor, current, alumni);
    }

public PageResult<PublicationVO> publications(int page, int size, Integer year, String type, boolean publishedOnly) {
        LambdaQueryWrapper<PublicationEntity> query = new LambdaQueryWrapper<PublicationEntity>()
                .eq(publishedOnly, PublicationEntity::getPublished, true)
                .eq(year != null, PublicationEntity::getPubYear, year)
                .eq(Texts.blankToNull(type) != null, PublicationEntity::getPubType, type)
                .orderByDesc(PublicationEntity::getPubYear)
                .orderByDesc(PublicationEntity::getId);
        Page<PublicationEntity> result = publicationMapper.selectPage(Pages.of(page, size), query);
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords().stream().map(CatalogServiceImpl::publicationView).toList());
    }

public List<Integer> publicationYears() {
        return publicationMapper.selectList(new LambdaQueryWrapper<PublicationEntity>()
                        .eq(PublicationEntity::getPublished, true)
                        .select(PublicationEntity::getPubYear)
                        .groupBy(PublicationEntity::getPubYear)
                        .orderByDesc(PublicationEntity::getPubYear))
                .stream().map(PublicationEntity::getPubYear).distinct().toList();
    }

public List<CategoryVO> categories() {
        return categoryMapper.selectList(new LambdaQueryWrapper<CategoryEntity>().orderByAsc(CategoryEntity::getSortOrder))
                .stream().map(CatalogServiceImpl::categoryView).toList();
    }

public List<TagVO> tags() {
        return tagMapper.selectList(new LambdaQueryWrapper<TagEntity>().orderByAsc(TagEntity::getName))
                .stream().map(row -> new TagVO(row.getId(), row.getName())).toList();
    }

@Transactional
    public CategoryVO saveCategory(AuthUser admin, Long id, String name, Integer sortOrder) {
        String value = Texts.blankToNull(name);
        if (value == null || value.length() > 64) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "分类名称长度需为 1 到 64 字");
        }
        CategoryEntity category = id == null ? new CategoryEntity() : categoryMapper.selectById(id);
        if (category == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "分类不存在");
        }
        category.setName(value);
        category.setSortOrder(sortOrder == null ? 0 : sortOrder);
        if (id == null) {
            categoryMapper.insert(category);
        } else {
            categoryMapper.updateById(category);
        }
        auditService.log(admin.id(), "SAVE_CATEGORY", "CATEGORY", category.getId(), value);
        return categoryView(category);
    }

@Transactional
    public void deleteCategory(AuthUser admin, Long id) {
        categoryMapper.deleteById(id);
        auditService.log(admin.id(), "DELETE_CATEGORY", "CATEGORY", id, null);
    }

@Transactional
    public void deleteTag(AuthUser admin, Long id) {
        tagMapper.deleteById(id);
        auditService.log(admin.id(), "DELETE_TAG", "TAG", id, null);
    }

@Transactional
    public DirectionAdminVO saveDirection(AuthUser admin, DirectionDTO input) {
        DirectionEntity row = input.id() == null ? new DirectionEntity() : directionMapper.selectById(input.id());
        if (row == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "研究方向不存在");
        }
        row.setCode(input.code());
        row.setName(input.name());
        row.setSummary(input.summary());
        row.setDescription(input.description());
        row.setSortOrder(input.sortOrder() == null ? 0 : input.sortOrder());
        row.setPublished(Boolean.TRUE.equals(input.published()));
        if (input.id() == null) {
            directionMapper.insert(row);
        } else {
            directionMapper.updateById(row);
        }
        auditService.log(admin.id(), "SAVE_DIRECTION", "DIRECTION", row.getId(), row.getName());
        return directionAdmin(row);
    }

@Transactional
    public ProjectVO saveProject(AuthUser admin, ProjectDTO input) {
        if (directionMapper.selectById(input.directionId()) == null) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "研究方向不存在");
        }
        ProjectEntity row = input.id() == null ? new ProjectEntity() : projectMapper.selectById(input.id());
        if (row == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "课题项目不存在");
        }
        row.setDirectionId(input.directionId());
        row.setTitle(input.title());
        row.setSummary(input.summary());
        row.setSortOrder(input.sortOrder() == null ? 0 : input.sortOrder());
        row.setPublished(Boolean.TRUE.equals(input.published()));
        if (input.id() == null) {
            projectMapper.insert(row);
        } else {
            projectMapper.updateById(row);
        }
        auditService.log(admin.id(), "SAVE_PROJECT", "PROJECT", row.getId(), row.getTitle());
        return projectView(row);
    }

@Transactional
    public void deleteProject(AuthUser admin, Long id) {
        projectMapper.deleteById(id);
        auditService.log(admin.id(), "DELETE_PROJECT", "PROJECT", id, null);
    }

@Transactional
    public MemberAdminVO saveMember(AuthUser admin, MemberDTO input) {
        if (!List.of("ADVISOR", "CURRENT", "ALUMNI").contains(input.groupType())) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "成员分组不正确");
        }
        if (Texts.blankToNull(input.name()) == null) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "请填写姓名");
        }
        TeamMemberEntity row = input.id() == null ? new TeamMemberEntity() : teamMemberMapper.selectById(input.id());
        if (row == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "成员不存在");
        }
        row.setName(input.name());
        row.setTitle(input.title());
        row.setOrganization(input.organization());
        row.setGroupType(input.groupType());
        row.setBio(input.bio());
        row.setResearchInterests(input.researchInterests());
        row.setEmail(input.email());
        row.setPhotoFileId(input.photoFileId());
        row.setSortOrder(input.sortOrder() == null ? 0 : input.sortOrder());
        row.setPublished(Boolean.TRUE.equals(input.published()));
        if (input.id() == null) {
            teamMemberMapper.insert(row);
        } else {
            teamMemberMapper.updateById(row);
        }
        if (row.getPhotoFileId() != null) {
            fileService.replaceLinks(FileService.TEAM_MEMBER, row.getId(), "PHOTO", List.of(row.getPhotoFileId()), admin);
        }
        auditService.log(admin.id(), "SAVE_MEMBER", "TEAM_MEMBER", row.getId(), row.getName());
        return memberAdmin(row);
    }

@Transactional
    public void deleteMember(AuthUser admin, Long id) {
        teamMemberMapper.deleteById(id);
        auditService.log(admin.id(), "DELETE_MEMBER", "TEAM_MEMBER", id, null);
    }

@Transactional
    public PublicationVO savePublication(AuthUser admin, PublicationDTO input) {
        if (Texts.blankToNull(input.title()) == null || Texts.blankToNull(input.authors()) == null || input.pubYear() == null) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "论文需要标题、作者和年份");
        }
        PublicationEntity row = input.id() == null ? new PublicationEntity() : publicationMapper.selectById(input.id());
        if (row == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "论文不存在");
        }
        row.setTitle(input.title());
        row.setAuthors(input.authors());
        row.setPubYear(input.pubYear());
        row.setPubType(input.pubType());
        row.setVenue(input.venue());
        row.setUrl(input.url());
        row.setSummary(input.summary());
        if (input.directionId() != null) {
            row.setDirectionId(input.directionId());
        }
        row.setFeatured(Boolean.TRUE.equals(input.featured()));
        row.setPublished(Boolean.TRUE.equals(input.published()));
        if (input.id() == null) {
            publicationMapper.insert(row);
        } else {
            publicationMapper.updateById(row);
        }
        auditService.log(admin.id(), "SAVE_PUBLICATION", "PUBLICATION", row.getId(), row.getTitle());
        return publicationView(row);
    }

@Transactional
    public void deletePublication(AuthUser admin, Long id) {
        publicationMapper.deleteById(id);
        auditService.log(admin.id(), "DELETE_PUBLICATION", "PUBLICATION", id, null);
    }

@Transactional
    public void saveHome(AuthUser admin, String intro, String footerNote, List<Long> postIds) {
        HomeSettingsEntity settings = homeSettingsMapper.selectById(1);
        settings.setIntro(intro == null ? "" : intro.trim());
        settings.setFooterNote(footerNote == null ? "" : footerNote.trim());
        settings.setUpdatedAt(Texts.now());
        homeSettingsMapper.updateById(settings);
        homeFeatureMapper.delete(new LambdaQueryWrapper<HomeFeatureEntity>().eq(HomeFeatureEntity::getKind, "POST"));
        int order = 0;
        if (postIds != null) {
            for (Long postId : postIds) {
                PostEntity post = postMapper.selectById(postId);
                PostRevisionEntity revision = post == null || post.getPublishedRevisionId() == null
                        ? null : postRevisionMapper.selectById(post.getPublishedRevisionId());
                if (post == null || !Boolean.TRUE.equals(post.getPublished()) || revision == null
                        || revision.getVisibility() != Visibility.PUBLIC) {
                    throw new ApiException(ErrorCode.VALIDATION_ERROR, "首页只能推荐已发布的公开文章");
                }
                HomeFeatureEntity feature = new HomeFeatureEntity();
                feature.setKind("POST");
                feature.setRefId(postId);
                feature.setSortOrder(order++);
                homeFeatureMapper.insert(feature);
            }
        }
        auditService.log(admin.id(), "SAVE_HOME", "HOME", 1L, null);
    }

public List<DirectionAdminVO> allDirections() {
        return directionMapper.selectList(new LambdaQueryWrapper<DirectionEntity>().orderByAsc(DirectionEntity::getSortOrder))
                .stream().map(CatalogServiceImpl::directionAdmin).toList();
    }

public List<ProjectVO> projects(Long directionId, boolean publishedOnly) {
        return projectMapper.selectList(new LambdaQueryWrapper<ProjectEntity>()
                .eq(ProjectEntity::getDirectionId, directionId)
                .eq(publishedOnly, ProjectEntity::getPublished, true)
                .orderByAsc(ProjectEntity::getSortOrder))
                .stream().map(CatalogServiceImpl::projectView).toList();
    }

public List<MemberAdminVO> allMembers() {
        return teamMemberMapper.selectList(new LambdaQueryWrapper<TeamMemberEntity>().orderByAsc(TeamMemberEntity::getSortOrder))
                .stream().map(CatalogServiceImpl::memberAdmin).toList();
    }

private List<PostCardVO> featuredPosts() {
        List<HomeFeatureEntity> features = homeFeatureMapper.selectList(new LambdaQueryWrapper<HomeFeatureEntity>()
                .eq(HomeFeatureEntity::getKind, "POST").orderByAsc(HomeFeatureEntity::getSortOrder));
        List<PostCardVO> cards = new ArrayList<>();
        for (HomeFeatureEntity feature : features) {
            PostEntity post = postMapper.selectById(feature.getRefId());
            if (post == null || !Boolean.TRUE.equals(post.getPublished()) || post.getPublishedRevisionId() == null) {
                continue;
            }
            PostRevisionEntity revision = postRevisionMapper.selectById(post.getPublishedRevisionId());
            if (revision == null || revision.getVisibility() != Visibility.PUBLIC) {
                continue;
            }
            UserEntity author = userMapper.selectById(post.getAuthorId());
            cards.add(new PostCardVO(post.getId(), revision.getTitle(), revision.getSummary(), revision.getVisibility().name(),
                    author == null ? "" : author.getDisplayName(), null, List.of(), post.getPublishedAt()));
        }
        return cards;
    }

private List<PublicationVO> featuredPublications(boolean publishedOnly) {
        return publicationMapper.selectList(new LambdaQueryWrapper<PublicationEntity>()
                        .eq(publishedOnly, PublicationEntity::getPublished, true)
                        .eq(PublicationEntity::getFeatured, true)
                        .orderByDesc(PublicationEntity::getPubYear))
                .stream().map(CatalogServiceImpl::publicationView).toList();
    }

private DirectionVO directionView(DirectionEntity row, boolean withProjects) {
        List<ProjectVO> projects = withProjects ? projects(row.getId(), true) : List.of();
        return new DirectionVO(row.getId(), row.getCode(), row.getName(), row.getSummary(), row.getDescription(), projects);
    }

private MemberVO memberView(TeamMemberEntity row) {
        return new MemberVO(row.getId(), row.getName(), row.getTitle(), row.getOrganization(), row.getGroupType(),
                row.getBio(), row.getResearchInterests(), row.getEmail(), row.getPhotoFileId());
    }

private static CategoryVO categoryView(CategoryEntity row) {
        return new CategoryVO(row.getId(), row.getName(), row.getSortOrder());
    }

private static DirectionAdminVO directionAdmin(DirectionEntity row) {
        return new DirectionAdminVO(row.getId(), row.getCode(), row.getName(), row.getSummary(), row.getDescription(),
                row.getSortOrder(), row.getPublished());
    }

private static ProjectVO projectView(ProjectEntity row) {
        return new ProjectVO(row.getId(), row.getDirectionId(), row.getTitle(), row.getSummary(), row.getSortOrder(), row.getPublished());
    }

private static MemberAdminVO memberAdmin(TeamMemberEntity row) {
        return new MemberAdminVO(row.getId(), row.getName(), row.getTitle(), row.getOrganization(), row.getGroupType(),
                row.getBio(), row.getResearchInterests(), row.getEmail(), row.getPhotoFileId(), row.getSortOrder(), row.getPublished());
    }

private static PublicationVO publicationView(PublicationEntity row) {
        return new PublicationVO(row.getId(), row.getTitle(), row.getAuthors(), row.getPubYear(), row.getPubType(), row.getVenue(),
                row.getUrl(), row.getSummary(), row.getDirectionId(), row.getFeatured(), row.getPublished());
    }

private static ResourceCardVO resourceCard(ResourceCardRow row) {
        return new ResourceCardVO(row.getId(), row.getName(), row.getSummary(), row.getCategory(), row.getVersionLabel(),
                row.getPlatform(), row.getVisibility(), row.getPublishedAt(), row.getAuthorName());
    }
}
