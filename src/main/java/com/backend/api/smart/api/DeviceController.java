package com.backend.api.smart.api;

import com.backend.api.smart.application.DeviceCommandApplicationService;
import com.backend.api.smart.application.DeviceQueryApplicationService;
import com.backend.api.smart.domain.Device;
import com.backend.api.smart.api.dto.DeviceCreationDto;
import com.backend.api.smart.api.dto.SmallDeviceProjection;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Device controller that provides crud actions on Device entity
 */
@RestController
@RequestMapping(path = "/api/v1/devices")
public class DeviceController {
    private final DeviceQueryApplicationService deviceQueryApplicationService;
    private final DeviceCommandApplicationService deviceCommandApplicationService;

    public DeviceController(DeviceQueryApplicationService deviceQueryApplicationService,
                             DeviceCommandApplicationService deviceCommandApplicationService) {
        this.deviceQueryApplicationService = deviceQueryApplicationService;
        this.deviceCommandApplicationService = deviceCommandApplicationService;
    }

    @GetMapping()
    public List<SmallDeviceProjection> getSmallDevices() {
        return deviceQueryApplicationService.getSmallDevices();
    }

    @PostMapping
    public Device createDevice(@Valid @RequestBody DeviceCreationDto dto) {
        return deviceCommandApplicationService.createDevice(dto);
    }

    @DeleteMapping(path = "/{deviceId}")
    public void deleteDevice(@Valid @PathVariable("deviceId") String deviceId) {
        deviceCommandApplicationService.deleteDevice(deviceId);
    }
}
