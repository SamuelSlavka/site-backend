package com.backend.api.smart.controller;

import com.backend.api.modules.smart.application.DeviceCommandApplicationService;
import com.backend.api.modules.smart.application.DeviceQueryApplicationService;
import com.backend.api.smart.entity.Device;
import com.backend.api.smart.model.DeviceCreationDto;
import com.backend.api.smart.model.SmallDeviceProjection;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Device controller that provides crud actions on Device entity
 */
@RestController
@RequestMapping(path = "/api/v1/devices")
public class DeviceController {
    private final Logger logger = LoggerFactory.getLogger((DeviceController.class));
    private final DeviceQueryApplicationService deviceQueryApplicationService;
    private final DeviceCommandApplicationService deviceCommandApplicationService;

    public DeviceController(DeviceQueryApplicationService deviceQueryApplicationService,
                             DeviceCommandApplicationService deviceCommandApplicationService) {
        this.deviceQueryApplicationService = deviceQueryApplicationService;
        this.deviceCommandApplicationService = deviceCommandApplicationService;
    }

    /**
     * Get endpoint that fetches list of devices without their measurements
     *
     * @return returns body of HTTP response with list of devices
     */
    @GetMapping()
    public List<SmallDeviceProjection> getSmallDevices() {
        this.logger.info("Started fetching slim devices from");
        return deviceQueryApplicationService.getSmallDevices();
    }

    /**
     * Post endpoint to create measuring device
     *
     * @param dto object with new name and flag to update empty
     * @return returns new Device
     */
    @PostMapping
    public Device createDevice(@Valid @RequestBody DeviceCreationDto dto) {
        this.logger.info("Started creating measurement created at {}", dto.getName());
        return deviceCommandApplicationService.createDevice(dto);
    }


    /**
     * Delete endpoint to delete measuring device
     *
     * @param deviceId device id
     */
    @DeleteMapping(path = "/{deviceId}")
    public void deleteDevice(@Valid @PathVariable("deviceId") String deviceId) {
        this.logger.info("Started deleting device");
        deviceCommandApplicationService.deleteDevice(deviceId);
    }
}
