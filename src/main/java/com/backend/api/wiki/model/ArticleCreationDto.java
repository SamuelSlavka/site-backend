package com.backend.api.wiki.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ArticleCreationDto {
    @NotBlank
    private String title;
    @NotNull
    private Boolean isPrivate;
    @NotNull
    private Boolean isPubliclyEditable;
}
