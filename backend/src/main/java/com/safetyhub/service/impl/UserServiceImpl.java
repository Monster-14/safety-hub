package com.safetyhub.service.impl;

import com.safetyhub.service.UserService;

import java.util.regex.Pattern;

import org.springframework.security.crypto.password.PasswordEncoder;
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
import com.safetyhub.security.AuthUser;
import com.safetyhub.pojo.vo.UserVO;
import com.safetyhub.security.JwtService;
import com.safetyhub.common.Role;
import com.safetyhub.pojo.entity.UserEntity;
import com.safetyhub.mapper.UserMapper;


@Service
public class UserServiceImpl implements UserService {
private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{3,32}$");

private final UserMapper userMapper;

private final PasswordEncoder passwordEncoder;

private final JwtService jwtService;

private final AuditService auditService;

public UserServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtService jwtService, AuditService auditService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

public UserEntity authenticate(String username, String password) {
        UserEntity user = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username));
        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "用户名或密码错误");
        }
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new ApiException(ErrorCode.FORBIDDEN, "账号已停用");
        }
        return user;
    }

public String issue(UserEntity user) {
        return jwtService.issue(user);
    }

public UserVO view(UserEntity user) {
        return new UserVO(user.getId(), user.getUsername(), user.getDisplayName(), user.getRole().name(), user.getEmail(), user.getBio(), Boolean.TRUE.equals(user.getEnabled()));
    }

public UserVO view(AuthUser user) {
        return view(requireUser(user.id()));
    }

@Transactional
    public String changePassword(AuthUser actor, String oldPassword, String newPassword) {
        UserEntity user = requireUser(actor.id());
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "原密码不正确");
        }
        UserService.validatePassword(newPassword);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setTokenVersion(user.getTokenVersion() + 1);
        user.setUpdatedAt(Texts.now());
        userMapper.updateById(user);
        return jwtService.issue(user);
    }

@Transactional
    public void logout(AuthUser actor) {
        UserEntity user = requireUser(actor.id());
        user.setTokenVersion(user.getTokenVersion() + 1);
        user.setUpdatedAt(Texts.now());
        userMapper.updateById(user);
    }

@Transactional
    public UserVO updateProfile(AuthUser actor, String displayName, String email, String bio) {
        UserEntity user = requireUser(actor.id());
        user.setDisplayName(requireDisplayName(displayName));
        user.setEmail(Texts.blankToNull(email));
        user.setBio(limit(Texts.blankToNull(bio), 500, "个人简介"));
        user.setUpdatedAt(Texts.now());
        userMapper.updateById(user);
        return view(user);
    }

public PageResult<UserVO> list(int page, int size, String keyword) {
        String like = Texts.like(keyword);
        LambdaQueryWrapper<UserEntity> query = new LambdaQueryWrapper<UserEntity>()
                .and(like != null, wrapper -> wrapper.like(UserEntity::getUsername, keyword.trim()).or().like(UserEntity::getDisplayName, keyword.trim()))
                .orderByDesc(UserEntity::getId);
        Page<UserEntity> result = userMapper.selectPage(Pages.of(page, size), query);
        return new PageResult<>(result.getCurrent(), result.getSize(), result.getTotal(), result.getRecords().stream().map(this::view).toList());
    }

@Transactional
    public UserVO create(AuthUser actor, String username, String password, String displayName, Role role) {
        if (!USERNAME.matcher(username).matches()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "用户名需为 3 到 32 位字母、数字或下划线");
        }
        UserService.validatePassword(password);
        if (userMapper.selectCount(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getUsername, username)) > 0) {
            throw new ApiException(ErrorCode.CONFLICT, "用户名已存在");
        }
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setDisplayName(requireDisplayName(displayName));
        user.setRole(role);
        user.setEnabled(true);
        user.setTokenVersion(0);
        user.setCreatedAt(Texts.now());
        user.setUpdatedAt(user.getCreatedAt());
        userMapper.insert(user);
        auditService.log(actor.id(), "CREATE_USER", "USER", user.getId(), username);
        return view(user);
    }

@Transactional
    public UserVO update(AuthUser actor, Long id, String displayName, Role role, Boolean enabled, String email) {
        UserEntity user = requireUser(id);
        if (displayName != null) {
            user.setDisplayName(requireDisplayName(displayName));
        }
        if (email != null) {
            user.setEmail(Texts.blankToNull(email));
        }
        if (role != null && role != user.getRole()) {
            ensureNotLastAdmin(user, role, user.getEnabled());
            user.setRole(role);
            user.setTokenVersion(user.getTokenVersion() + 1);
            auditService.log(actor.id(), "CHANGE_ROLE", "USER", user.getId(), role.name());
        }
        if (enabled != null && enabled != Boolean.TRUE.equals(user.getEnabled())) {
            if (!enabled) {
                ensureNotLastAdmin(user, user.getRole(), false);
                if (user.getId().equals(actor.id())) {
                    throw new ApiException(ErrorCode.VALIDATION_ERROR, "不能停用当前登录的管理员");
                }
            }
            user.setEnabled(enabled);
            user.setTokenVersion(user.getTokenVersion() + 1);
            auditService.log(actor.id(), enabled ? "ENABLE_USER" : "DISABLE_USER", "USER", user.getId(), user.getUsername());
        }
        user.setUpdatedAt(Texts.now());
        userMapper.updateById(user);
        return view(user);
    }

public UserEntity requireUser(Long id) {
        UserEntity user = userMapper.selectById(id);
        if (user == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

private void ensureNotLastAdmin(UserEntity user, Role nextRole, Boolean nextEnabled) {
        if (user.getRole() != Role.ADMIN) {
            return;
        }
        boolean keepsAdmin = nextRole == Role.ADMIN && Boolean.TRUE.equals(nextEnabled);
        if (keepsAdmin) {
            return;
        }
        long admins = userMapper.selectCount(new LambdaQueryWrapper<UserEntity>()
                .eq(UserEntity::getRole, Role.ADMIN)
                .eq(UserEntity::getEnabled, true));
        if (admins <= 1) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "至少保留一个启用的管理员");
        }
    }

private static String requireDisplayName(String displayName) {
        String value = Texts.blankToNull(displayName);
        if (value == null || value.length() > 64) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "显示名长度需为 1 到 64 位");
        }
        return value;
    }

private static String limit(String value, int max, String label) {
        if (value != null && value.length() > max) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, label + "过长");
        }
        return value;
    }
}
