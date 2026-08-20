package com.backend.api.smart.application;

import com.backend.api.modules.smart.domain.MeasurementIngestPolicy;
import com.backend.api.security.error.UnauthorizedException;
import com.backend.api.smart.api.dto.MeasurementCreationDto;
import com.backend.api.smart.domain.Measurement;
import com.backend.api.smart.infrastructure.DeviceRepository;
import com.backend.api.smart.infrastructure.MeasurementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class MeasurementCommandApplicationService {
    private final Logger logger = LoggerFactory.getLogger(MeasurementCommandApplicationService.class);
    private final MeasurementRepository measurementRepository;
    private final DeviceRepository deviceRepository;
    private final MeasurementIngestPolicy measurementIngestPolicy;

    @Value("${API_KEY}")
    private String apiKey;

    public MeasurementCommandApplicationService(MeasurementRepository measurementRepository,
                                                DeviceRepository deviceRepository,
                                                MeasurementIngestPolicy measurementIngestPolicy) {
        this.measurementRepository = measurementRepository;
        this.deviceRepository = deviceRepository;
        this.measurementIngestPolicy = measurementIngestPolicy;
    }

    public Measurement createMeasurement(MeasurementCreationDto request, String providedApiKey) {
        if (!measurementIngestPolicy.isApiKeyValid(providedApiKey, apiKey)) {
            throw new UnauthorizedException("Invalid API key provided for measurement creation");
        }

        logger.info("Creating measurement for device {}", request.getDevice());
        Measurement measurement = new Measurement(request);
        
        var device = deviceRepository.findById(request.getDevice());
        if (device.isPresent()) {
            logger.info("Measurement linked to device {}", device.get().getId());
            measurement.setDevice(device.get());
        }

        measurementRepository.save(measurement);
        return measurement;
    }
}
