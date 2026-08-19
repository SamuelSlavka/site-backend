package com.backend.api.smart.controller;

import com.backend.api.modules.smart.application.MeasurementCommandApplicationService;
import com.backend.api.modules.smart.application.MeasurementQueryApplicationService;
import com.backend.api.security.error.UnauthorizedException;
import com.backend.api.smart.entity.Measurement;
import com.backend.api.smart.model.MeasurementCreationDto;
import com.backend.api.wiki.error.NotFoundException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Measurement controller that provides crud actions on Measurement entity
 */
@RestController
@RequestMapping(path = "/api/v1/measurements")
public class MeasurementController {

    private final Logger logger = LoggerFactory.getLogger((MeasurementController.class));
    private final MeasurementQueryApplicationService measurementQueryApplicationService;
    private final MeasurementCommandApplicationService measurementCommandApplicationService;

    public MeasurementController(MeasurementQueryApplicationService measurementQueryApplicationService,
                                  MeasurementCommandApplicationService measurementCommandApplicationService) {
        this.measurementQueryApplicationService = measurementQueryApplicationService;
        this.measurementCommandApplicationService = measurementCommandApplicationService;
    }

    /**
     * Get endpoint that fetches list of measurements
     *
     * @return returns body of HTTP response with list of measurements
     */
    @GetMapping
    public List<Measurement> getMeasurements(@RequestParam long offset, @RequestParam String deviceId) throws NotFoundException {
        this.logger.info("Started fetching measurements with {} offset and {} device", offset, deviceId);
        return measurementQueryApplicationService.getMeasurements(offset, deviceId);
    }

    /**
     * Get endpoint that fetches latest measurement
     *
     * @return returns body of HTTP response with list of measurements
     */
    @GetMapping(path = "/latest")
    public Measurement getLatestMeasurement() {
        this.logger.info("Started fetching measurements");
        return measurementQueryApplicationService.getLatestMeasurement();
    }

    @PostMapping
    public Measurement createMeasurement(@Valid @RequestBody MeasurementCreationDto request, @RequestHeader(value =
            "Api-Key") String apiKey) throws NotFoundException, UnauthorizedException {
        this.logger.info("Started creating measurement created at {} with key {}", request.getMeasuredAt(), apiKey);
        return measurementCommandApplicationService.createMeasurement(request, apiKey);
    }
}
