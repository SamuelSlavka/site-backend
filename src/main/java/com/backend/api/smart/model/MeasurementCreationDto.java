package com.backend.api.smart.model;

import org.springframework.lang.NonNull;

import java.time.LocalDateTime;

public class MeasurementCreationDto {
    @NonNull
    private Double temperature;
    @NonNull
    private Double humidity;
    @NonNull
    private LocalDateTime measuredAt;
    @NonNull
    private String device;

    public MeasurementCreationDto(@NonNull Double temperature, @NonNull Double humidity,
                                   @NonNull LocalDateTime measuredAt, @NonNull String device) {
        this.temperature = temperature;
        this.humidity = humidity;
        this.measuredAt = measuredAt;
        this.device = device;
    }

    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public Double getHumidity() { return humidity; }
    public void setHumidity(Double humidity) { this.humidity = humidity; }
    public LocalDateTime getMeasuredAt() { return measuredAt; }
    public void setMeasuredAt(LocalDateTime measuredAt) { this.measuredAt = measuredAt; }
    public String getDevice() { return device; }
    public void setDevice(String device) { this.device = device; }
}
