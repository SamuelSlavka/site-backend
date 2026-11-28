package com.backend.api.smart.repository;

import com.backend.api.Utils.PostgresTestcontainersConfig;
import com.backend.api.smart.entity.Device;
import com.backend.api.smart.entity.Measurement;
import com.backend.api.smart.model.MeasurementCreationDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@SpringBootTest
@Import(PostgresTestcontainersConfig.class)
@Sql(statements = "TRUNCATE TABLE measurement, device CASCADE")
class MeasurementRepositoryTest {
    private static final LocalDateTime T0 = LocalDateTime.of(2026, 1, 1, 0, 0);

    @Autowired
    private MeasurementRepository measurementRepository;
    @Autowired
    private DeviceRepository deviceRepository;

    private Device kitchen;

    @BeforeEach
    void setUp() {
        kitchen = deviceRepository.save(new Device("kitchen", true));
        Device garage = deviceRepository.save(new Device("garage", false));
        // interleave two devices: kitchen at even minutes 0..18, garage at odd minutes 1..19
        for (int minute = 0; minute < 20; minute++) {
            Device device = minute % 2 == 0 ? kitchen : garage;
            Measurement m = new Measurement(new MeasurementCreationDto((double) minute, 50.0, T0.plusMinutes(minute),
                    device.getId()));
            m.setDevice(device);
            measurementRepository.save(m);
        }
    }

    private static List<Double> temperatures(List<Measurement> measurements) {
        return measurements.stream().map(Measurement::getTemperature).toList();
    }

    @Test
    void wholeHistorySamplingCountsOnlyTheRequestedDevice() {
        // kitchen has 10 rows (0,2,...,18); every 2nd of *its* rows is minutes 2,6,10,14,18
        List<Measurement> sampled = measurementRepository.findAllWithoutOffset(kitchen.getId(), 2);
        assertThat(temperatures(sampled)).containsExactly(18.0, 14.0, 10.0, 6.0, 2.0);
    }

    @Test
    void windowedSamplingCountsWithinTheWindow() {
        // kitchen rows after minute 9: 10,12,14,16,18 -> every 2nd is 12,16
        List<Measurement> sampled = measurementRepository.findAllWithOffsetAndFilter(kitchen.getId(), T0.plusMinutes(9), 2);
        assertThat(temperatures(sampled)).containsExactly(16.0, 12.0);
    }

    @Test
    @Transactional // bulk JPQL delete needs a transaction (the service method provides it in production)
    void bulkDeleteRemovesOnlyThatDevicesMeasurements() {
        int deleted = measurementRepository.deleteByDevice(kitchen);
        assertThat(deleted).isEqualTo(10);
        assertThat(measurementRepository.count()).isEqualTo(10);
    }
}
