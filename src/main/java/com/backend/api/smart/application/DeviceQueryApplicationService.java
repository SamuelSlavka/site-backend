package com.backend.api.smart.application;

import com.backend.api.smart.api.dto.SmallDeviceProjection;
import com.backend.api.smart.infrastructure.DeviceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeviceQueryApplicationService {
    private final DeviceRepository deviceRepository;

    public DeviceQueryApplicationService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    public List<SmallDeviceProjection> getSmallDevices() {
        return deviceRepository.findSmallDevices();
    }
}
