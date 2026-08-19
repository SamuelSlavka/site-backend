package com.backend.api.modules.smart.application;

import com.backend.api.smart.model.SmallDeviceProjection;
import com.backend.api.smart.service.DeviceService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeviceQueryApplicationService {
    private final DeviceService deviceService;

    public DeviceQueryApplicationService(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    public List<SmallDeviceProjection> getSmallDevices() {
        return deviceService.getSmallDevices();
    }
}
