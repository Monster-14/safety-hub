package com.safetyhub.service;

import java.util.List;

import com.safetyhub.common.PageResult;
import com.safetyhub.pojo.dto.DirectionDTO;
import com.safetyhub.pojo.dto.MemberDTO;
import com.safetyhub.pojo.dto.ProjectDTO;
import com.safetyhub.pojo.dto.PublicationDTO;
import com.safetyhub.security.AuthUser;
import com.safetyhub.pojo.vo.CategoryVO;
import com.safetyhub.pojo.vo.DirectionAdminVO;
import com.safetyhub.pojo.vo.DirectionVO;
import com.safetyhub.pojo.vo.HomeVO;
import com.safetyhub.pojo.vo.MemberAdminVO;
import com.safetyhub.pojo.vo.ProjectVO;
import com.safetyhub.pojo.vo.PublicationVO;
import com.safetyhub.pojo.vo.TagVO;
import com.safetyhub.pojo.vo.TeamVO;

public interface CatalogService {
    HomeVO home(AuthUser user);

    List<DirectionVO> directions(boolean publishedOnly);

    DirectionVO direction(String code, boolean includeUnpublished);

    TeamVO team(boolean publishedOnly);

    PageResult<PublicationVO> publications(int page, int size, Integer year, String type, boolean publishedOnly);

    List<Integer> publicationYears();

    List<CategoryVO> categories();

    List<TagVO> tags();

    CategoryVO saveCategory(AuthUser admin, Long id, String name, Integer sortOrder);

    void deleteCategory(AuthUser admin, Long id);

    void deleteTag(AuthUser admin, Long id);

    DirectionAdminVO saveDirection(AuthUser admin, DirectionDTO input);

    ProjectVO saveProject(AuthUser admin, ProjectDTO input);

    void deleteProject(AuthUser admin, Long id);

    MemberAdminVO saveMember(AuthUser admin, MemberDTO input);

    void deleteMember(AuthUser admin, Long id);

    PublicationVO savePublication(AuthUser admin, PublicationDTO input);

    void deletePublication(AuthUser admin, Long id);

    void saveHome(AuthUser admin, String intro, String footerNote, List<Long> postIds);

    List<DirectionAdminVO> allDirections();

    List<ProjectVO> projects(Long directionId, boolean publishedOnly);

    List<MemberAdminVO> allMembers();
}
