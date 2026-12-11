package com.thadsayan.heracles.shared.response;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public record OffsetResponse<T>(
        List<T> items,
        long offset,
        int limit,
        long total,
        boolean hasMore
) {
    public static <T> OffsetResponse<T> from(Page<T> page, Pageable pageable) {
        long offset = pageable.getOffset();
        return new OffsetResponse<>(
                page.getContent(),
                offset,
                pageable.getPageSize(),
                page.getTotalElements(),
                offset + page.getNumberOfElements() < page.getTotalElements()
        );
    }
}