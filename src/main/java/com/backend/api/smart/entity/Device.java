package com.backend.api.smart.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private String name;

    private Boolean isMain = false;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, mappedBy = "device")
    private Set<Measurement> measurements = new HashSet<>();

    public Device() {}

    public Device(String id, String name, Boolean isMain, Set<Measurement> measurements) {
        this.id = id;
        this.name = name;
        this.isMain = isMain;
        this.measurements = measurements;
    }

    public Device(String name) {
        this.name = name;
        this.isMain = false;
    }

    public Device(String name, Boolean isMain) {
        this.name = name;
        this.isMain = isMain;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Boolean getIsMain() { return isMain; }
    public void setIsMain(Boolean isMain) { this.isMain = isMain; }
    public Set<Measurement> getMeasurements() { return measurements; }
    public void setMeasurements(Set<Measurement> measurements) { this.measurements = measurements; }
}
