package com.work.dto;

import lombok.Getter;

import java.util.List;

/** 목록과 전체 개수, 현재 페이지 정보를 화면에 전달하는 공통 페이징 결과다. */
@Getter
public class PageResult<T> {
    private final List<T> items;
    private final long totalCount;
    private final int page;
    private final int size;
    private final int totalPages;

    public PageResult(List<T> items, long totalCount, int page, int size) {
        this.items = items;
        this.totalCount = totalCount;
        this.page = page;
        this.size = size;
        this.totalPages = Math.max(1, (int) Math.ceil((double) totalCount / size));
    }

    public boolean isFirst() {
        return page <= 1;
    }

    public boolean isLast() {
        return page >= totalPages;
    }
}
