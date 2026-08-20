package com.backend.api.smart.api;

import com.backend.api.smart.application.MeasurementCommandApplicationService;
import com.backend.api.smart.application.MeasurementQueryApplicationService;
import com.backend.api.security.error.UnauthorizedException;
import com.backend.api.smart.domain.Measurement;
import com.backend.api.smart.api.dto.MeasurementCreationDto;
import com.backend.api.smart.domain.exception.NotFoundException;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Measurement controller that provides crud actions on Measurement entity
 */
@RestController
@RequestMapping(path = "/api/v1/measurements")
public class MeasurementController {

    private final MeasurementQueryApplicationService measurementQueryApplicationService;
    private final MeasurementCommandApplicationService measurementCommandApplicationService;

    public MeasurementController(MeasurementQueryApplicationService measurementQueryApplicationService,
                                  MeasurementCommandApplicationService measurementCommandApplicationService) {
        this.measurementQueryApplicationService = measurementQueryApplicationService;
        this.measurementCommandApplicationService = measurementCommandApplicationService;
    }

    @GetMapping
    public List<Measurement> getMeasurements(@RequestParam long offset, @RequestParam String deviceId) {
        return measurementQueryApplicationService.getMeasurements(offset, deviceId);
    }

    @GetMapping(path = "/latest")
    public Measurement getLatestMeasurement() {
        return measurementQueryApplicationService.getLatestMeasurement();
    }

    @PostMapping
    public Measurement createMeasurement(@Valid @RequestBody MeasurementCreationDto request, @RequestHeader(value =
            "Api-Key") String apiKey) {
        return measurementCommandApplicationService.createMeasurement(request, apiKey);
    }
}
