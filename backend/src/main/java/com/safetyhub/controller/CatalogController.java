package com.safetyhub.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.safetyhub.common.PageResult;
import com.safetyhub.common.Result;
import com.safetyhub.pojo.dto.CategoryDTO;
import com.safetyhub.pojo.dto.DirectionDTO;
import com.safetyhub.pojo.dto.HomeDTO;
import com.safetyhub.pojo.dto.MemberDTO;
import com.safetyhub.pojo.dto.ProjectDTO;
import com.safetyhub.pojo.dto.PublicationDTO;
import com.safetyhub.security.CurrentUser;
import com.safetyhub.service.AuditService;
import com.safetyhub.service.CatalogService;
import com.safetyhub.pojo.vo.AuditLogVO;
import com.safetyhub.pojo.vo.CategoryVO;
import com.safetyhub.pojo.vo.DirectionAdminVO;
import com.safetyhub.pojo.vo.DirectionVO;
import com.safetyhub.pojo.vo.HomeVO;
import com.safetyhub.pojo.vo.MemberAdminVO;
import com.safetyhub.pojo.vo.ProjectVO;
import com.safetyhub.pojo.vo.PublicationVO;
import com.safetyhub.pojo.vo.TagVO;
import com.safetyhub.pojo.vo.TeamVO;
import com.safetyhub.pojo.vo.YearListVO;

@RestController
public class CatalogController {
    private final CatalogService catalogService;
    private final AuditService auditService;

    public CatalogController(CatalogService catalogService, AuditService auditService) {
        this.catalogService = catalogService;
        this.auditService = auditService;
    }

    @GetMapping("/api/home")
    public Result<HomeVO> home() {
        return Result.success(catalogService.home(CurrentUser.optional().orElse(null)));
    }

    @GetMapping("/api/directions")
    public Result<List<DirectionVO>> directions() {
        return Result.success(catalogService.directions(true));
    }

    @GetMapping("/api/directions/{code}")
    public Result<DirectionVO> direction(@PathVariable String code) {
        return Result.success(catalogService.direction(code, false));
    }

    @GetMapping("/api/team")
    public Result<TeamVO> team() {
        return Result.success(catalogService.team(true));
    }

    @GetMapping("/api/publications")
    public Result<PageResult<PublicationVO>> publications(@RequestParam(defaultValue = "1") int page,
                                                           @RequestParam(defaultValue = "10") int size,
                                                           @RequestParam(required = false) Integer year,
                                                           @RequestParam(required = false) String type) {
        return Result.success(catalogService.publications(page, size, year, type, true));
    }

    @GetMapping("/api/publications/meta")
    public Result<YearListVO> years() {
        return Result.success(new YearListVO(catalogService.publicationYears()));
    }

    @GetMapping("/api/categories")
    public Result<List<CategoryVO>> categories() {
        return Result.success(catalogService.categories());
    }

    @GetMapping("/api/tags")
    public Result<List<TagVO>> tags() {
        return Result.success(catalogService.tags());
    }

    @PostMapping("/api/admin/categories")
    public Result<CategoryVO> createCategory(@RequestBody CategoryDTO request) {
        return Result.success(catalogService.saveCategory(CurrentUser.requireAdmin(), null, request.name(), request.sortOrder()));
    }

    @PutMapping("/api/admin/categories/{id}")
    public Result<CategoryVO> updateCategory(@PathVariable Long id, @RequestBody CategoryDTO request) {
        return Result.success(catalogService.saveCategory(CurrentUser.requireAdmin(), id, request.name(), request.sortOrder()));
    }

    @DeleteMapping("/api/admin/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        catalogService.deleteCategory(CurrentUser.requireAdmin(), id);
        return Result.success();
    }

    @DeleteMapping("/api/admin/tags/{id}")
    public Result<Void> deleteTag(@PathVariable Long id) {
        catalogService.deleteTag(CurrentUser.requireAdmin(), id);
        return Result.success();
    }

    @GetMapping("/api/admin/directions")
    public Result<List<DirectionAdminVO>> adminDirections() {
        CurrentUser.requireAdmin();
        return Result.success(catalogService.allDirections());
    }

    @PutMapping("/api/admin/directions")
    public Result<DirectionAdminVO> saveDirection(@RequestBody DirectionDTO direction) {
        return Result.success(catalogService.saveDirection(CurrentUser.requireAdmin(), direction));
    }

    @GetMapping("/api/admin/directions/{id}/projects")
    public Result<List<ProjectVO>> projects(@PathVariable Long id) {
        CurrentUser.requireAdmin();
        return Result.success(catalogService.projects(id, false));
    }

    @PutMapping("/api/admin/projects")
    public Result<ProjectVO> saveProject(@RequestBody ProjectDTO project) {
        return Result.success(catalogService.saveProject(CurrentUser.requireAdmin(), project));
    }

    @DeleteMapping("/api/admin/projects/{id}")
    public Result<Void> deleteProject(@PathVariable Long id) {
        catalogService.deleteProject(CurrentUser.requireAdmin(), id);
        return Result.success();
    }

    @GetMapping("/api/admin/team")
    public Result<List<MemberAdminVO>> adminTeam() {
        CurrentUser.requireAdmin();
        return Result.success(catalogService.allMembers());
    }

    @PutMapping("/api/admin/team")
    public Result<MemberAdminVO> saveMember(@RequestBody MemberDTO member) {
        return Result.success(catalogService.saveMember(CurrentUser.requireAdmin(), member));
    }

    @DeleteMapping("/api/admin/team/{id}")
    public Result<Void> deleteMember(@PathVariable Long id) {
        catalogService.deleteMember(CurrentUser.requireAdmin(), id);
        return Result.success();
    }

    @GetMapping("/api/admin/publications")
    public Result<PageResult<PublicationVO>> adminPublications(@RequestParam(defaultValue = "1") int page,
                                                                @RequestParam(defaultValue = "10") int size) {
        CurrentUser.requireAdmin();
        return Result.success(catalogService.publications(page, size, null, null, false));
    }

    @PutMapping("/api/admin/publications")
    public Result<PublicationVO> savePublication(@RequestBody PublicationDTO publication) {
        return Result.success(catalogService.savePublication(CurrentUser.requireAdmin(), publication));
    }

    @DeleteMapping("/api/admin/publications/{id}")
    public Result<Void> deletePublication(@PathVariable Long id) {
        catalogService.deletePublication(CurrentUser.requireAdmin(), id);
        return Result.success();
    }

    @PutMapping("/api/admin/home")
    public Result<Void> saveHome(@RequestBody HomeDTO request) {
        catalogService.saveHome(CurrentUser.requireAdmin(), request.intro(), request.footerNote(), request.postIds());
        return Result.success();
    }

    @GetMapping("/api/admin/audit-logs")
    public Result<PageResult<AuditLogVO>> audit(@RequestParam(defaultValue = "1") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        CurrentUser.requireAdmin();
        return Result.success(auditService.list(page, size));
    }
}
