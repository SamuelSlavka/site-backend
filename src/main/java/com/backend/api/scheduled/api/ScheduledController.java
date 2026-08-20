package com.backend.api.scheduled.api;

import com.backend.api.scheduled.application.ScheduledApplicationService;
import com.backend.api.scheduled.domain.Forecast;
import com.backend.api.scheduled.domain.Weather;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for weather and stocks
 */
@RestController
@RequestMapping(path = "/api/v1/scheduled")
public class ScheduledController {
    private final ScheduledApplicationService scheduledApplicationService;

    public ScheduledController(ScheduledApplicationService scheduledApplicationService) {
        this.scheduledApplicationService = scheduledApplicationService;
    }

    @GetMapping(path = "/weather")
    public Weather getWeather() {
        return scheduledApplicationService.getLatestWeather();
    }

    @GetMapping(path = "/forecast")
    public Forecast getForecast() {
        return scheduledApplicationService.getLatestForecast();
    }

    @GetMapping(path = "/stocks")
    public String getStocks() {
        return scheduledApplicationService.getLatestStocks();
    }
}
