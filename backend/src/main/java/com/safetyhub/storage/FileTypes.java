package com.safetyhub.storage;

import java.util.Locale;
import java.util.Set;

import com.safetyhub.exception.ApiException;
import com.safetyhub.exception.ErrorCode;

public final class FileTypes {
    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp", "pdf", "zip", "md", "txt", "csv", "docx", "xlsx", "pptx");

    private FileTypes() {
    }

    public static String extension(String filename) {
        String name = filename == null ? "" : filename.replace("\\", "/");
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "文件需要允许的扩展名");
        }
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    public static String safeName(String filename) {
        String name = filename == null ? "file" : filename.replace("\\", "/");
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        name = name.replaceAll("[\\r\\n\\u0000]", "");
        if (name.isBlank() || name.length() > 200) {
            return "file";
        }
        return name;
    }

    public static String detect(String extension, byte[] sample) {
        if (!ALLOWED.contains(extension)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "不支持该文件类型");
        }
        return switch (extension) {
            case "png" -> image(sample, "image/png", bytes(0x89, 0x50, 0x4E, 0x47));
            case "jpg", "jpeg" -> image(sample, "image/jpeg", bytes(0xFF, 0xD8, 0xFF));
            case "gif" -> gif(sample);
            case "webp" -> webp(sample);
            case "pdf" -> image(sample, "application/pdf", "%PDF".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            case "zip", "docx", "xlsx", "pptx" -> zip(extension, sample);
            default -> text(sample, extension);
        };
    }

    private static String image(byte[] sample, String type, byte[] magic) {
        if (!startsWith(sample, magic)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "文件内容与扩展名不一致");
        }
        return type;
    }

    private static String gif(byte[] sample) {
        if (startsWith(sample, "GIF87a".getBytes(java.nio.charset.StandardCharsets.US_ASCII))
                || startsWith(sample, "GIF89a".getBytes(java.nio.charset.StandardCharsets.US_ASCII))) {
            return "image/gif";
        }
        throw new ApiException(ErrorCode.VALIDATION_ERROR, "文件内容与扩展名不一致");
    }

    private static String webp(byte[] sample) {
        if (sample.length >= 12 && startsWith(sample, "RIFF".getBytes(java.nio.charset.StandardCharsets.US_ASCII))
                && sample[8] == 'W' && sample[9] == 'E' && sample[10] == 'B' && sample[11] == 'P') {
            return "image/webp";
        }
        throw new ApiException(ErrorCode.VALIDATION_ERROR, "文件内容与扩展名不一致");
    }

    private static String zip(String extension, byte[] sample) {
        if (!(startsWith(sample, bytes(0x50, 0x4B, 0x03, 0x04))
                || startsWith(sample, bytes(0x50, 0x4B, 0x05, 0x06))
                || startsWith(sample, bytes(0x50, 0x4B, 0x07, 0x08)))) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "文件内容与扩展名不一致");
        }
        return switch (extension) {
            case "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            case "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            case "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation";
            default -> "application/zip";
        };
    }

    private static String text(byte[] sample, String extension) {
        int length = Math.min(sample.length, 8192);
        String prefix = new String(sample, 0, length, java.nio.charset.StandardCharsets.UTF_8).trim().toLowerCase(Locale.ROOT);
        if (prefix.startsWith("<!doctype") || prefix.startsWith("<html") || prefix.startsWith("<script") || prefix.startsWith("<?php")) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "不能上传可执行的网页文件");
        }
        for (int i = 0; i < length; i++) {
            if (sample[i] == 0) {
                throw new ApiException(ErrorCode.VALIDATION_ERROR, "文本文件内容不正确");
            }
        }
        return switch (extension) {
            case "csv" -> "text/csv";
            case "md" -> "text/markdown";
            default -> "text/plain";
        };
    }

    private static boolean startsWith(byte[] sample, byte[] magic) {
        if (sample.length < magic.length) {
            return false;
        }
        for (int i = 0; i < magic.length; i++) {
            if (sample[i] != magic[i]) {
                return false;
            }
        }
        return true;
    }

    private static byte[] bytes(int... values) {
        byte[] result = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = (byte) values[i];
        }
        return result;
    }
}
