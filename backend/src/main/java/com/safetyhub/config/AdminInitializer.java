package com.safetyhub.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.safetyhub.common.Texts;
import com.safetyhub.common.Role;
import com.safetyhub.pojo.entity.UserEntity;
import com.safetyhub.mapper.UserMapper;
import com.safetyhub.service.UserService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Component
public class AdminInitializer implements ApplicationRunner {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final SafetyHubProperties properties;

    public AdminInitializer(UserMapper userMapper, PasswordEncoder passwordEncoder, SafetyHubProperties properties) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        long admins = userMapper.selectCount(new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getRole, Role.ADMIN));
        if (admins > 0) {
            return;
        }
        String username = Texts.blankToNull(properties.getAdmin().getUsername());
        String password = properties.getAdmin().getPassword();
        if (username == null || password == null || password.isBlank()) {
            log.warn("尚未创建管理员。在当前环境的 yml 中填写 safetyhub.admin.username 和 safetyhub.admin.password 后重启，将创建首个管理员。");
            return;
        }
        UserService.validatePassword(password);
        UserEntity admin = new UserEntity();
        admin.setUsername(username);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setDisplayName(Texts.blankToNull(properties.getAdmin().getDisplayName()) == null ? "管理员" : properties.getAdmin().getDisplayName().trim());
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        admin.setTokenVersion(0);
        admin.setCreatedAt(Texts.now());
        admin.setUpdatedAt(admin.getCreatedAt());
        userMapper.insert(admin);
        log.info("已创建管理员账号 {}", username);
    }
}
