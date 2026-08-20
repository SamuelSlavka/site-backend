package com.backend.api.wiki.api.dto;

import org.springframework.lang.NonNull;

import java.util.Objects;

public class RevisionCreationDto {
    @NonNull
    private String title;
    @NonNull
    private String text;

    public RevisionCreationDto(@NonNull String title, @NonNull String text) {
        this.title = title;
        this.text = text;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RevisionCreationDto that = (RevisionCreationDto) o;
        return Objects.equals(title, that.title) && Objects.equals(text, that.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, text);
    }
}
