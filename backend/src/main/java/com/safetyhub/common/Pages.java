package com.safetyhub.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public final class Pages {
    private Pages() {
    }

    public static int normalizePage(int page) {
        return Math.max(page, 1);
    }

    public static int normalizeSize(int size) {
        if (size < 1) {
            return 10;
        }
        return Math.min(size, 50);
    }

    public static <T> Page<T> of(int page, int size) {
        return new Page<>(normalizePage(page), normalizeSize(size));
    }

    public static <T> PageResult<T> result(Page<T> page) {
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords());
    }
}
