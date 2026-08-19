package com.backend.api.core.model;

import org.springframework.lang.NonNull;

import java.util.Objects;

public class PaginationDto {
    @NonNull
    private Integer page = 0;
    @NonNull
    private Integer pageSize = 10;

    public PaginationDto() {}

    public PaginationDto(@NonNull Integer page, @NonNull Integer pageSize) {
        this.page = page;
        this.pageSize = pageSize;
    }

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }
    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        PaginationDto that = (PaginationDto) o;
        return Objects.equals(page, that.page) && Objects.equals(pageSize, that.pageSize);
    }

    @Override
    public int hashCode() {
        return Objects.hash(page, pageSize);
    }
}
