package com.backend.api.scheduled;

import com.backend.api.scheduled.entity.Forecast;
import com.backend.api.scheduled.entity.Weather;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * ApiServiceImpl reads OpenWeather responses with a plain {@code new RestTemplate()} and swallows any failure,
 * so a JSON-mapping regression (e.g. after a Jackson upgrade) would silently stop weather updates.
 * These tests parse recorded-shape payloads through the same default RestTemplate converters.
 */
class OpenWeatherDeserializationTest {

    private <T> T fetch(String fixture, Class<T> type) {
        RestTemplate restTemplate = new RestTemplate();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restTemplate).build();
        server.expect(r -> { }).andRespond(withSuccess(new ClassPathResource("openweather/" + fixture),
                MediaType.APPLICATION_JSON));
        return restTemplate.getForObject("https://api.openweathermap.org/data/2.5/x", type);
    }

    @Test
    void parsesCurrentWeather() {
        Weather weather = fetch("weather.json", Weather.class);

        assertThat(weather.getMain().getTemp()).isEqualTo(3.42);
        assertThat(weather.getMain().getFeels_like()).isEqualTo(0.51);
        assertThat(weather.getMain().getTemp_min()).isEqualTo(2.18);
        assertThat(weather.getMain().getTemp_max()).isEqualTo(4.55);
        assertThat(weather.getMain().getHumidity()).isEqualTo(81.0);
        assertThat(weather.getSys().getSunrise()).isEqualTo("1764311418");
        assertThat(weather.getSys().getSunset()).isEqualTo("1764341372");
        assertThat(weather.getWeatherInner()).singleElement().satisfies(d -> {
            assertThat(d.getMain()).isEqualTo("Clouds");
            assertThat(d.getDescription()).isEqualTo("broken clouds");
            assertThat(d.getIcon()).isEqualTo("04d");
        });
        // OpenWeather's top-level "id" is the city id; it must not become the entity's primary key
        assertThat(weather.getId()).isNull();
    }

    @Test
    void parsesForecast() {
        Forecast forecast = fetch("forecast.json", Forecast.class);

        assertThat(forecast.getList()).hasSize(2);
        Weather first = forecast.getList().get(0);
        assertThat(first.getDtTxt()).isEqualTo(LocalDateTime.of(2025, 11, 28, 15, 0));
        assertThat(first.getPop()).isZero(); // 0.27 truncated into the Integer column, as before
        assertThat(forecast.getList().get(1).getPop()).isEqualTo(1);
        assertThat(first.getMain().getTemp()).isEqualTo(2.9);
        assertThat(first.getWeatherInner()).singleElement()
                .satisfies(d -> assertThat(d.getDescription()).isEqualTo("light rain"));
    }
}
