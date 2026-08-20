package com.backend.api.smart.application;

import com.backend.api.smart.api.dto.DeviceCreationDto;
import com.backend.api.smart.domain.Device;
import com.backend.api.smart.domain.exception.NotFoundException;
import com.backend.api.smart.infrastructure.DeviceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class DeviceCommandApplicationService {
    private final Logger logger = LoggerFactory.getLogger(DeviceCommandApplicationService.class);
    private final DeviceRepository deviceRepository;

    public DeviceCommandApplicationService(DeviceRepository deviceRepository) {
        this.deviceRepository = deviceRepository;
    }

    public Device createDevice(DeviceCreationDto dto) {
        logger.info("Creating device {}", dto.getName());
        Device device;
        if (Objects.isNull(dto.getIsMain())) {
            device = new Device(dto.getName());
        } else {
            device = new Device(dto.getName(), dto.getIsMain());
        }
        deviceRepository.save(device);
        return device;
    }

    public void deleteDevice(String id) {
        Device device = deviceRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Device " + id + " not found"));
        logger.info("Deleting device {}", id);
        deviceRepository.delete(device);
    }
}
