package com.backend.api.smart.entity;

import com.backend.api.smart.model.MeasurementCreationDto;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Measurement {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    private Double temperature;
    private Double humidity;

    @Column(name = "measured_at")
    private LocalDateTime measuredAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "device_id")
    @JsonIgnore
    private Device device;

    public Measurement() {}

    public Measurement(String id, Double temperature, Double humidity, LocalDateTime measuredAt, Device device) {
        this.id = id;
        this.temperature = temperature;
        this.humidity = humidity;
        this.measuredAt = measuredAt;
        this.device = device;
    }

    public Measurement(MeasurementCreationDto dto) {
        this.temperature = dto.getTemperature();
        this.humidity = dto.getHumidity();
        this.measuredAt = dto.getMeasuredAt();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public Double getHumidity() { return humidity; }
    public void setHumidity(Double humidity) { this.humidity = humidity; }
    public LocalDateTime getMeasuredAt() { return measuredAt; }
    public void setMeasuredAt(LocalDateTime measuredAt) { this.measuredAt = measuredAt; }
    public Device getDevice() { return device; }
    public void setDevice(Device device) { this.device = device; }
}
