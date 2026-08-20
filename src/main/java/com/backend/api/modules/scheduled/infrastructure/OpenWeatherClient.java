package com.backend.api.modules.scheduled.infrastructure;

import com.backend.api.scheduled.domain.Forecast;
import com.backend.api.scheduled.domain.Weather;
import org.springframework.web.client.RestClientException;

public interface OpenWeatherClient {
    Weather fetchCurrentWeather(String apiKey) throws RestClientException;

    Forecast fetchForecast(String apiKey) throws RestClientException;
}
