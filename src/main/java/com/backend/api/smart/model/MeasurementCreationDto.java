package com.backend.api.smart.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MeasurementCreationDto {
    @NotNull
    private Double temperature;
    @NotNull
    private Double humidity;
    @NotNull
    private LocalDateTime measuredAt;
    @NotBlank
    private String device;
}
