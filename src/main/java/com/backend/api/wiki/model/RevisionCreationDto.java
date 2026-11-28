package com.backend.api.wiki.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RevisionCreationDto {
    @NotBlank
    private String title;
    @NotBlank
    private String text;
}
