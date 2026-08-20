package com.backend.api.scheduled.application;

import com.backend.api.modules.scheduled.infrastructure.OpenWeatherClient;
import com.backend.api.scheduled.constants.Constants;
import com.backend.api.scheduled.domain.Forecast;
import com.backend.api.scheduled.domain.Weather;
import com.backend.api.scheduled.infrastructure.ForecastRepository;
import com.backend.api.scheduled.infrastructure.WeatherRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

@Service
public class ScheduledApplicationService {
    private static final Logger logger = LoggerFactory.getLogger(ScheduledApplicationService.class);

    @Value("${OPEN_WEATHER_API}")
    private String weatherApiKey;

    private final OpenWeatherClient openWeatherClient;
    private final ForecastRepository forecastRepository;
    private final WeatherRepository weatherRepository;

    public ScheduledApplicationService(OpenWeatherClient openWeatherClient, ForecastRepository forecastRepository,
                                       WeatherRepository weatherRepository) {
        this.openWeatherClient = openWeatherClient;
        this.forecastRepository = forecastRepository;
        this.weatherRepository = weatherRepository;
    }

    @Transactional
    public void callStocksApi() {
        logger.info("StocksTask executed");
    }

    public String getLatestStocks() {
        return "";
    }

    @Transactional
    public void callWeatherApi() {
        try {
            Weather weatherResponse = openWeatherClient.fetchCurrentWeather(weatherApiKey);
            Optional<Forecast> forecast = forecastRepository.findById(Constants.WEATHER_ID);
            if (weatherResponse != null && forecast.isPresent()) {
                weatherRepository.deleteByForecastId(Constants.WEATHER_ID);
                weatherResponse.setForecast(forecast.get());
                weatherRepository.save(weatherResponse);
                logger.info("Weather updated");
            }
            logger.info("Weather Task executed");
        } catch (RestClientException e) {
            logger.error("Weather Task failed", e);
        }
    }

    public Weather getLatestWeather() {
        Optional<Forecast> fr = forecastRepository.findById(Constants.WEATHER_ID);
        return fr.map(forecast -> forecast.getList().isEmpty() ? null : forecast.getList().get(0)).orElse(null);
    }

    @Transactional
    public void callForecastApi() {
        try {
            Forecast forecastResponse = openWeatherClient.fetchForecast(weatherApiKey);
            if (forecastResponse != null) {
                forecastResponse.setId(Constants.FORECAST_ID);
                weatherRepository.deleteByForecastId(Constants.FORECAST_ID);
                forecastRepository.save(forecastResponse);
                logger.info("Forecast updated");
            }
            logger.info("Forecast Task executed");
        } catch (RestClientException e) {
            logger.error("Forecast Task failed", e);
        }
    }

    public Forecast getLatestForecast() {
        Optional<Forecast> fr = forecastRepository.findById(Constants.FORECAST_ID);
        return fr.orElse(null);
    }
}
