package com.backend.api.smart.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Measuring device. Its measurements are queried through MeasurementRepository instead of a mapped collection,
 * which would load the device's whole history every time the device is loaded.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Device {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String name;

    private Boolean isMain = false;

    public Device(String name, Boolean isMain) {
        this.name = name;
        this.isMain = Boolean.TRUE.equals(isMain);
    }
}
