package com.backend.api.wiki.api.dto;

import org.springframework.lang.NonNull;

public class ArticleCreationDto {
    @NonNull
    private String title;
    @NonNull
    private Boolean isPrivate;
    @NonNull
    private Boolean isPubliclyEditable;

    public ArticleCreationDto(@NonNull String title, @NonNull Boolean isPrivate, @NonNull Boolean isPubliclyEditable) {
        this.title = title;
        this.isPrivate = isPrivate;
        this.isPubliclyEditable = isPubliclyEditable;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Boolean getIsPrivate() { return isPrivate; }
    public void setIsPrivate(Boolean isPrivate) { this.isPrivate = isPrivate; }
    public Boolean getIsPubliclyEditable() { return isPubliclyEditable; }
    public void setIsPubliclyEditable(Boolean isPubliclyEditable) { this.isPubliclyEditable = isPubliclyEditable; }
}
