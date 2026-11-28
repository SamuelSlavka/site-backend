package com.backend.api.scheduled;

import com.backend.api.Utils.PostgresTestcontainersConfig;
import com.backend.api.scheduled.cosntants.Constants;
import com.backend.api.scheduled.service.ApiServiceImpl;
import com.backend.api.scheduled.tasks.ScheduledTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Runs the scheduled OpenWeather import end to end (HTTP mocked, real Postgres).
 * The service swallows exceptions, so asserting on stored rows is the only signal that an import works.
 */
@ActiveProfiles("test")
@SpringBootTest
@Import(PostgresTestcontainersConfig.class)
class ApiServiceImplTest {

    @MockitoBean
    private ScheduledTask scheduledTask; // keep the fixed-rate job from calling the real API mid-test

    @Autowired
    private ApiServiceImpl apiService;
    @Autowired
    private JdbcTemplate jdbc;

    private MockRestServiceServer openWeather;

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM weather_description");
        jdbc.update("DELETE FROM weather");
        // seeded by V7 migration in real databases; the test profile's create-drop schema loses them
        jdbc.update("INSERT INTO forecast (id) VALUES (?), (?) ON CONFLICT DO NOTHING", Constants.weatherId, Constants.forecastId);
        RestTemplate restTemplate = (RestTemplate) ReflectionTestUtils.getField(apiService, "restTemplate");
        openWeather = MockRestServiceServer.bindTo(restTemplate).build();
    }

    private void respondWith(String urlPrefix, String fixture) {
        openWeather.expect(requestTo(startsWith(urlPrefix)))
                .andRespond(withSuccess(new ClassPathResource("openweather/" + fixture), MediaType.APPLICATION_JSON));
    }

    private int weatherRows(Long forecastId) {
        return jdbc.queryForObject("SELECT count(*) FROM weather WHERE forecast_id = ?", Integer.class, forecastId);
    }

    @Test
    void weatherImportStoresCurrentWeather() {
        respondWith(Constants.weatherBaseUrl, "weather.json");
        apiService.callWeatherApi();
        openWeather.verify();

        assertThat(weatherRows(Constants.weatherId)).isEqualTo(1);
        Map<String, Object> row = jdbc.queryForMap(
                "SELECT w.temp, w.sunrise, d.description FROM weather w JOIN weather_description d ON d.weather_id = w.id "
                        + "WHERE w.forecast_id = ?", Constants.weatherId);
        assertThat(row).containsEntry("temp", 3.42).containsEntry("sunrise", "1764311418")
                .containsEntry("description", "broken clouds");
    }

    @Test
    void weatherImportReplacesPreviousWeather() {
        respondWith(Constants.weatherBaseUrl, "weather.json");
        respondWith(Constants.weatherBaseUrl, "weather.json");
        apiService.callWeatherApi();
        apiService.callWeatherApi();
        openWeather.verify();

        assertThat(weatherRows(Constants.weatherId)).isEqualTo(1);
    }

    @Test
    void forecastImportStoresAllEntries() {
        respondWith(Constants.forecastBaseUrl, "forecast.json");
        apiService.callForecastApi();
        openWeather.verify();

        assertThat(weatherRows(Constants.forecastId)).isEqualTo(2);
    }
}
