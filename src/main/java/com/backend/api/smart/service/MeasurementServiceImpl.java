package com.backend.api.smart.service;

import com.backend.api.core.error.NotFoundException;
import com.backend.api.smart.entity.Device;
import com.backend.api.smart.entity.Measurement;
import com.backend.api.smart.model.MeasurementCreationDto;
import com.backend.api.smart.repository.DeviceRepository;
import com.backend.api.smart.repository.MeasurementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class MeasurementServiceImpl implements MeasurementService {
    private static final Logger logger = LoggerFactory.getLogger(MeasurementServiceImpl.class);

    /** "all" view: every 6th measurement over the whole history. */
    private static final int ALL_SAMPLE_EVERY = 6;
    /** Views longer than a day: every 3rd measurement. */
    private static final int LONG_SAMPLE_EVERY = 3;

    private final MeasurementRepository measurementRepository;
    private final DeviceRepository deviceRepository;

    public MeasurementServiceImpl(MeasurementRepository measurementRepository, DeviceRepository deviceRepository) {
        this.measurementRepository = measurementRepository;
        this.deviceRepository = deviceRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Measurement getLatestMeasurement() {
        Device device = deviceRepository.findFirstByIsMainTrue();
        return Objects.nonNull(device) ? measurementRepository.findFirst(device) : null;
    }

    /**
     * @param offset days to look back: 0 = whole history (sampled), 1 = last day (every measurement),
     *               more = last {@code offset} days (sampled)
     */
    @Override
    @Transactional(readOnly = true)
    public List<Measurement> getMeasurementsFrom(long offset, String deviceId) {
        Device device = findDevice(deviceId);
        LocalDateTime start = LocalDateTime.now().minusDays(offset);
        if (offset == 0) {
            return measurementRepository.findAllWithoutOffset(device.getId(), ALL_SAMPLE_EVERY);
        } else if (offset == 1) {
            return measurementRepository.findAllWithOffset(device, start);
        }
        return measurementRepository.findAllWithOffsetAndFilter(device.getId(), start, LONG_SAMPLE_EVERY);
    }

    @Override
    @Transactional
    public Measurement createMeasurement(MeasurementCreationDto dto) {
        Measurement measurement = new Measurement(dto);
        measurement.setDevice(findDevice(dto.getDevice()));
        measurementRepository.save(measurement);
        logger.debug("Stored measurement for device {}", dto.getDevice());
        return measurement;
    }

    private Device findDevice(String id) {
        return deviceRepository.findById(id).orElseThrow(() -> new NotFoundException("Device not found"));
    }
}
