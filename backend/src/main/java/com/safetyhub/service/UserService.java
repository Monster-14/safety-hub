package com.safetyhub.service;

import com.safetyhub.common.PageResult;
import com.safetyhub.common.Role;
import com.safetyhub.pojo.entity.UserEntity;
import com.safetyhub.exception.ApiException;
import com.safetyhub.exception.ErrorCode;
import com.safetyhub.security.AuthUser;
import com.safetyhub.pojo.vo.UserVO;

public interface UserService {
    UserEntity authenticate(String username, String password);

    String issue(UserEntity user);

    UserVO view(UserEntity user);

    UserVO view(AuthUser user);

    String changePassword(AuthUser actor, String oldPassword, String newPassword);

    void logout(AuthUser actor);

    UserVO updateProfile(AuthUser actor, String displayName, String email, String bio);

    PageResult<UserVO> list(int page, int size, String keyword);

    UserVO create(AuthUser actor, String username, String password, String displayName, Role role);

    UserVO update(AuthUser actor, Long id, String displayName, Role role, Boolean enabled, String email);

    UserEntity requireUser(Long id);

    static void validatePassword(String password) {
        if (password == null || password.length() < 8 || password.length() > 72) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "密码长度需为 8 到 72 位");
        }
    }
}
