package com.backend.api.scheduled.service;

import com.backend.api.scheduled.constants.Constants;
import com.backend.api.scheduled.entity.Forecast;
import com.backend.api.scheduled.entity.Weather;
import com.backend.api.scheduled.repository.ForecastRepository;
import com.backend.api.scheduled.repository.WeatherRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
public class ApiServiceImpl implements ApiService {

    private static final Logger logger = LoggerFactory.getLogger(ApiServiceImpl.class);

    private final RestTemplate restTemplate = new RestTemplate();

    private final String weatherApiKey;
    private final ForecastRepository forecastRepository;
    private final WeatherRepository weatherRepository;

    public ApiServiceImpl(@Value("${OPEN_WEATHER_API}") String weatherApiKey, ForecastRepository forecastRepository,
                          WeatherRepository weatherRepository) {
        this.weatherApiKey = weatherApiKey;
        this.forecastRepository = forecastRepository;
        this.weatherRepository = weatherRepository;
    }

    @Override
    @Transactional
    public void callStocksApi() {
        logger.info("StocksTask executed");
    }

    public String getLatestStocks() {
        return "";
    }

    @Override
    @Transactional
    public void callWeatherApi() {
        String weatherUrl = String.format("%s&appid=%s&units=metric", Constants.weatherBaseUrl, weatherApiKey);
        try {
            Weather weatherResponse = restTemplate.getForObject(weatherUrl, Weather.class);
            Optional<Forecast> forecast = forecastRepository.findById(Constants.weatherId);
            if (weatherResponse != null && forecast.isPresent()) {
                weatherRepository.deleteByForecastId(Constants.weatherId);
                weatherResponse.setForecast(forecast.get());
                weatherRepository.save(weatherResponse);
                logger.info("Weather updated");
            }
            logger.info("Weather Task executed");
        } catch (Exception e) {
            logger.warn("Weather Task failed", e);
        }
    }

    public Weather getLatestWeather() {
        Optional<Forecast> fr = forecastRepository.findById(Constants.weatherId);
        return fr.map(forecast -> forecast.getList().isEmpty() ? null : forecast.getList().get(0)).orElse(null);
    }

    @Override
    @Transactional
    public void callForecastApi() {
        String forecastUrl = String.format("%s&appid=%s&units=metric&cnt=9", Constants.forecastBaseUrl, weatherApiKey);
        try {
            Forecast forecastResponse = restTemplate.getForObject(forecastUrl, Forecast.class);
            if (forecastResponse != null) {
                forecastResponse.setId(Constants.forecastId);
                weatherRepository.deleteByForecastId(Constants.forecastId);
                forecastRepository.save(forecastResponse);
                logger.info("Forecast updated");
            }
            logger.info("Forecast Task executed");
        } catch (Exception e) {
            logger.warn("Forecast Task failed", e);
        }
    }

    public Forecast getLatestForecast() {
        Optional<Forecast> fr = forecastRepository.findById(Constants.forecastId);
        return fr.orElse(null);
    }
}
