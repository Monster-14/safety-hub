package com.safetyhub.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.safetyhub.exception.ApiException;
import com.safetyhub.exception.ErrorCode;
import com.safetyhub.config.SafetyHubProperties;

import jakarta.annotation.PostConstruct;

@Component
public class LocalFileStorage {
    private static final Pattern KEY = Pattern.compile("[0-9a-fA-F\\-]{36}");
    private final SafetyHubProperties properties;
    private Path root;

    public LocalFileStorage(SafetyHubProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    void prepare() throws IOException {
        root = Path.of(properties.getStorage().getLocation()).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public String newKey() {
        return UUID.randomUUID().toString();
    }

    public void write(String key, byte[] bytes) throws IOException {
        Path target = resolve(key);
        Files.write(target, bytes);
    }

    public InputStream read(String key) throws IOException {
        return Files.newInputStream(resolve(key));
    }

    private Path resolve(String key) {
        if (key == null || !KEY.matcher(key).matches() || key.contains("..")) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "文件标识不正确");
        }
        Path target = root.resolve(key).normalize();
        if (!target.startsWith(root)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "文件标识不正确");
        }
        return target;
    }
}
