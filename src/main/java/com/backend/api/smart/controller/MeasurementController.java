package com.backend.api.smart.controller;

import com.backend.api.smart.entity.Measurement;
import com.backend.api.smart.model.MeasurementCreationDto;
import com.backend.api.smart.service.MeasurementService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

/**
 * Measurements: read publicly by the dashboard, written by devices that authenticate with the {@code Api-Key} header.
 */
@RestController
@RequestMapping(path = "/api/v1/measurements")
public class MeasurementController {
    private final MeasurementService measurementService;
    private final byte[] apiKey;

    public MeasurementController(MeasurementService measurementService, @Value("${API_KEY}") String apiKey) {
        this.measurementService = measurementService;
        this.apiKey = apiKey.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * @param offset days to look back, 0 for the whole history
     */
    @GetMapping
    public List<Measurement> getMeasurements(@RequestParam long offset, @RequestParam String deviceId) {
        return measurementService.getMeasurementsFrom(offset, deviceId);
    }

    /**
     * Latest measurement of the main device.
     */
    @GetMapping(path = "/latest")
    public Measurement getLatestMeasurement() {
        return measurementService.getLatestMeasurement();
    }

    @PostMapping
    public Measurement createMeasurement(@Valid @RequestBody MeasurementCreationDto request,
                                         @RequestHeader("Api-Key") String providedKey) {
        // constant-time comparison; never log the key
        if (apiKey.length == 0 || !MessageDigest.isEqual(apiKey, providedKey.getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong api key");
        }
        return measurementService.createMeasurement(request);
    }
}
