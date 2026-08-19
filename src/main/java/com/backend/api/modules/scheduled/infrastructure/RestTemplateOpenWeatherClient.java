package com.backend.api.modules.scheduled.infrastructure;

import com.backend.api.scheduled.constants.Constants;
import com.backend.api.scheduled.entity.Forecast;
import com.backend.api.scheduled.entity.Weather;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class RestTemplateOpenWeatherClient implements OpenWeatherClient {
    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public Weather fetchCurrentWeather(String apiKey) throws RestClientException {
        String weatherUrl = String.format("%s&appid=%s&units=metric", Constants.WEATHER_BASE_URL, apiKey);
        return restTemplate.getForObject(weatherUrl, Weather.class);
    }

    @Override
    public Forecast fetchForecast(String apiKey) throws RestClientException {
        String forecastUrl = String.format("%s&appid=%s&units=metric&cnt=9", Constants.FORECAST_BASE_URL, apiKey);
        return restTemplate.getForObject(forecastUrl, Forecast.class);
    }
}
