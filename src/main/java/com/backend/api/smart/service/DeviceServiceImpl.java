package com.backend.api.smart.service;

import com.backend.api.core.error.NotFoundException;
import com.backend.api.smart.entity.Device;
import com.backend.api.smart.model.DeviceCreationDto;
import com.backend.api.smart.model.SmallDeviceProjection;
import com.backend.api.smart.repository.DeviceRepository;
import com.backend.api.smart.repository.MeasurementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DeviceServiceImpl implements DeviceService {
    private static final Logger logger = LoggerFactory.getLogger(DeviceServiceImpl.class);

    private final DeviceRepository deviceRepository;
    private final MeasurementRepository measurementRepository;

    public DeviceServiceImpl(DeviceRepository deviceRepository, MeasurementRepository measurementRepository) {
        this.deviceRepository = deviceRepository;
        this.measurementRepository = measurementRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SmallDeviceProjection> getSmallDevices() {
        return deviceRepository.findSmallDevices();
    }

    @Override
    @Transactional
    public Device createDevice(DeviceCreationDto dto) {
        Device device = deviceRepository.save(new Device(dto.getName(), dto.getIsMain()));
        logger.info("Created device {}", device.getId());
        return device;
    }

    @Override
    @Transactional
    public void deleteDevice(String id) {
        Device device = deviceRepository.findById(id).orElseThrow(() -> new NotFoundException("Device not found"));
        int deleted = measurementRepository.deleteByDevice(device);
        deviceRepository.delete(device);
        logger.info("Deleted device {} and its {} measurements", id, deleted);
    }
}
