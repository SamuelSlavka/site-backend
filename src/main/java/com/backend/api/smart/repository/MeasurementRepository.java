package com.backend.api.smart.repository;

import com.backend.api.smart.entity.Device;
import com.backend.api.smart.entity.Measurement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MeasurementRepository extends JpaRepository<Measurement, String> {

    @Query("SELECT m FROM Measurement m WHERE m.device = ?1 ORDER BY m.measuredAt DESC LIMIT 1")
    Measurement findFirst(Device device);

    @Query("SELECT m FROM Measurement m WHERE m.device = ?1 AND m.measuredAt > ?2 ORDER BY m.measuredAt DESC")
    List<Measurement> findAllWithOffset(Device device, LocalDateTime start);

    /**
     * Every {@code every}-th measurement of one device since {@code start}, newest first.
     * Rows are numbered within the device and time window, so sampling is not skewed by other devices.
     */
    @Query(nativeQuery = true, value = """
            SELECT t.id, t.temperature, t.humidity, t.measured_at, t.device_id
            FROM (
                SELECT m.*, row_number() OVER (ORDER BY m.measured_at) AS rn
                FROM measurement m
                WHERE m.device_id = ?1 AND m.measured_at > ?2
            ) t
            WHERE t.rn % ?3 = 0
            ORDER BY t.measured_at DESC
            """)
    List<Measurement> findAllWithOffsetAndFilter(String deviceId, LocalDateTime start, Integer every);

    /** Every {@code every}-th measurement of one device over its whole history, newest first. */
    @Query(nativeQuery = true, value = """
            SELECT t.id, t.temperature, t.humidity, t.measured_at, t.device_id
            FROM (
                SELECT m.*, row_number() OVER (ORDER BY m.measured_at) AS rn
                FROM measurement m
                WHERE m.device_id = ?1
            ) t
            WHERE t.rn % ?2 = 0
            ORDER BY t.measured_at DESC
            """)
    List<Measurement> findAllWithoutOffset(String deviceId, Integer every);

    @Modifying
    @Query("DELETE FROM Measurement m WHERE m.device = ?1")
    int deleteByDevice(Device device);
}
