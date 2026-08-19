package com.backend.api.modules.smart.application;

import com.backend.api.modules.smart.domain.MeasurementIngestPolicy;
import com.backend.api.security.error.UnauthorizedException;
import com.backend.api.smart.entity.Measurement;
import com.backend.api.smart.model.MeasurementCreationDto;
import com.backend.api.smart.service.MeasurementService;
import com.backend.api.wiki.error.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class MeasurementCommandApplicationService {
    private final MeasurementService measurementService;
    private final MeasurementIngestPolicy measurementIngestPolicy;

    @Value("${API_KEY}")
    private String apiKey;

    public MeasurementCommandApplicationService(MeasurementService measurementService,
                                                 MeasurementIngestPolicy measurementIngestPolicy) {
        this.measurementService = measurementService;
        this.measurementIngestPolicy = measurementIngestPolicy;
    }

    public Measurement createMeasurement(MeasurementCreationDto request, String providedApiKey)
            throws NotFoundException, UnauthorizedException {
        if (!measurementIngestPolicy.isApiKeyValid(providedApiKey, apiKey)) {
            throw new UnauthorizedException("Wrong api key");
        }
        return measurementService.createMeasurement(request);
    }
}
