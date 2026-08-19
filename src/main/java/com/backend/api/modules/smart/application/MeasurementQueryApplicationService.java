package com.backend.api.modules.smart.application;

import com.backend.api.smart.entity.Measurement;
import com.backend.api.smart.service.MeasurementService;
import com.backend.api.wiki.error.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MeasurementQueryApplicationService {
    private final MeasurementService measurementService;

    public MeasurementQueryApplicationService(MeasurementService measurementService) {
        this.measurementService = measurementService;
    }

    public List<Measurement> getMeasurements(long offset, String deviceId) throws NotFoundException {
        return measurementService.getMeasurementsFrom(offset, deviceId);
    }

    public Measurement getLatestMeasurement() {
        return measurementService.getLatestMeasurement();
    }
}
