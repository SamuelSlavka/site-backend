package com.backend.api.smart.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceCreationDto {
    @NotBlank
    private String name;
    private Boolean isMain;
}
