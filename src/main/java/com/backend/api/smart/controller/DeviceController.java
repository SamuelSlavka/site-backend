package com.backend.api.smart.controller;

import com.backend.api.smart.entity.Device;
import com.backend.api.smart.model.DeviceCreationDto;
import com.backend.api.smart.model.SmallDeviceProjection;
import com.backend.api.smart.service.DeviceService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Devices: listed publicly; created and deleted by admins only (see WebSecurityConfig).
 */
@RestController
@RequestMapping(path = "/api/v1/devices")
public class DeviceController {
    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping
    public List<SmallDeviceProjection> getSmallDevices() {
        return deviceService.getSmallDevices();
    }

    @PostMapping
    public Device createDevice(@Valid @RequestBody DeviceCreationDto dto) {
        return deviceService.createDevice(dto);
    }

    @DeleteMapping(path = "/{deviceId}")
    public void deleteDevice(@PathVariable("deviceId") String deviceId) {
        deviceService.deleteDevice(deviceId);
    }
}
