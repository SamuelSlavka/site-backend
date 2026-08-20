package com.backend.api.wiki.api.dto;

import com.backend.api.wiki.domain.Category;

import java.util.List;
import java.util.Objects;

public class ArticleListItemDto {
    private String id;
    private String title;
    private String section;
    private String createdBy;
    private Boolean isPrivate;
    private Boolean isPubliclyEditable;
    private List<Category> categories;

    public ArticleListItemDto() {}

    public ArticleListItemDto(String id, String title, String section, String createdBy, Boolean isPrivate,
                               Boolean isPubliclyEditable, List<Category> categories) {
        this.id = id;
        this.title = title;
        this.section = section;
        this.createdBy = createdBy;
        this.isPrivate = isPrivate;
        this.isPubliclyEditable = isPubliclyEditable;
        this.categories = categories;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public Boolean getIsPrivate() { return isPrivate; }
    public void setIsPrivate(Boolean isPrivate) { this.isPrivate = isPrivate; }
    public Boolean getIsPubliclyEditable() { return isPubliclyEditable; }
    public void setIsPubliclyEditable(Boolean isPubliclyEditable) { this.isPubliclyEditable = isPubliclyEditable; }
    public List<Category> getCategories() { return categories; }
    public void setCategories(List<Category> categories) { this.categories = categories; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ArticleListItemDto that = (ArticleListItemDto) o;
        return Objects.equals(id, that.id)
                && Objects.equals(title, that.title)
                && Objects.equals(section, that.section)
                && Objects.equals(createdBy, that.createdBy)
                && Objects.equals(isPrivate, that.isPrivate)
                && Objects.equals(isPubliclyEditable, that.isPubliclyEditable)
                && Objects.equals(categories, that.categories);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, section, createdBy, isPrivate, isPubliclyEditable, categories);
    }
}
