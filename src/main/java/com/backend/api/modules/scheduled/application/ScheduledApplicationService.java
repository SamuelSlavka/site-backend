package com.backend.api.modules.scheduled.application;

import com.backend.api.scheduled.entity.Forecast;
import com.backend.api.scheduled.entity.Weather;
import com.backend.api.scheduled.service.ApiService;
import org.springframework.stereotype.Service;

@Service
public class ScheduledApplicationService {
    private final ApiService apiService;

    public ScheduledApplicationService(ApiService apiService) {
        this.apiService = apiService;
    }

    public void refreshFeeds() {
        apiService.callStocksApi();
        apiService.callWeatherApi();
        apiService.callForecastApi();
    }

    public Weather getLatestWeather() {
        return apiService.getLatestWeather();
    }

    public Forecast getLatestForecast() {
        return apiService.getLatestForecast();
    }

    public String getLatestStocks() {
        return apiService.getLatestStocks();
    }
}
