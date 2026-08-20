package com.backend.api.wiki.api.dto;

import com.backend.api.core.model.PaginationDto;
import org.springframework.lang.NonNull;

public class SectionPaginationDto extends PaginationDto {

    @NonNull
    private Integer limit;

    @NonNull
    private Integer initDepth;

    public SectionPaginationDto(@NonNull Integer limit, @NonNull Integer initDepth) {
        this.limit = limit;
        this.initDepth = initDepth;
    }

    public SectionPaginationDto(@NonNull Integer page, @NonNull Integer pageSize, @NonNull Integer limit,
                                @NonNull Integer initDepth) {
        super(page, pageSize);
        this.limit = limit;
        this.initDepth = initDepth;
    }

    public Integer getLimit() { return limit; }
    public void setLimit(Integer limit) { this.limit = limit; }
    public Integer getInitDepth() { return initDepth; }
    public void setInitDepth(Integer initDepth) { this.initDepth = initDepth; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SectionPaginationDto)) return false;
        if (!super.equals(o)) return false;
        SectionPaginationDto that = (SectionPaginationDto) o;
        return java.util.Objects.equals(limit, that.limit) && java.util.Objects.equals(initDepth, that.initDepth);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(super.hashCode(), limit, initDepth);
    }
}
