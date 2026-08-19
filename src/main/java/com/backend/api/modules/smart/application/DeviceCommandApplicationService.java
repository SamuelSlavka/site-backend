package com.backend.api.modules.smart.application;

import com.backend.api.smart.entity.Device;
import com.backend.api.smart.model.DeviceCreationDto;
import com.backend.api.smart.service.DeviceService;
import org.springframework.stereotype.Service;

@Service
public class DeviceCommandApplicationService {
    private final DeviceService deviceService;

    public DeviceCommandApplicationService(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    public Device createDevice(DeviceCreationDto dto) {
        return deviceService.createDevice(dto);
    }

    public void deleteDevice(String deviceId) {
        deviceService.deleteDevice(deviceId);
    }
}
