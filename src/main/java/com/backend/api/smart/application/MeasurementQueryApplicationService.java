package com.backend.api.smart.application;

import com.backend.api.smart.domain.Measurement;
import com.backend.api.smart.domain.exception.NotFoundException;
import com.backend.api.smart.infrastructure.DeviceRepository;
import com.backend.api.smart.infrastructure.MeasurementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import static java.time.LocalDateTime.now;

@Service
public class MeasurementQueryApplicationService {
    private final Logger logger = LoggerFactory.getLogger(MeasurementQueryApplicationService.class);
    private final MeasurementRepository measurementRepository;
    private final DeviceRepository deviceRepository;

    public MeasurementQueryApplicationService(MeasurementRepository measurementRepository,
                                              DeviceRepository deviceRepository) {
        this.measurementRepository = measurementRepository;
        this.deviceRepository = deviceRepository;
    }

    public List<Measurement> getMeasurements(long offset, String deviceId) throws NotFoundException {
        LocalDateTime start = now().minusDays(offset);
        var device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new NotFoundException("Device " + deviceId + " not found"));
        
        if (offset == 0) {
            return measurementRepository.findAllWithoutOffset(device.getId(), 6);
        } else if (offset == 1) {
            return measurementRepository.findAllWithOffset(device, start);
        } else {
            return measurementRepository.findAllWithOffsetAndFilter(device.getId(), start, 3);
        }
    }

    public Measurement getLatestMeasurement() {
        var device = deviceRepository.findFirstByIsMainTrue();
        if (device != null) {
            return measurementRepository.findFirst(device);
        }
        return null;
    }
}
