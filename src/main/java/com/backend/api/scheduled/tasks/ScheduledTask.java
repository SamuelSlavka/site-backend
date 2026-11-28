package com.backend.api.scheduled.tasks;

import lombok.RequiredArgsConstructor;
import com.backend.api.scheduled.service.ApiService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ScheduledTask {
    private final ApiService apiService;

    // Runs every 30 minutes
    @Scheduled(fixedRate = 1800000)
    public void performTask() {
        apiService.callStocksApi();
        apiService.callWeatherApi();
        apiService.callForecastApi();
    }
}
