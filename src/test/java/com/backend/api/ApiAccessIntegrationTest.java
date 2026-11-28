package com.backend.api;

import com.backend.api.Utils.PostgresTestcontainersConfig;
import com.backend.api.scheduled.tasks.ScheduledTask;
import com.backend.api.security.utils.KeycloakRoleConverter;
import com.backend.api.smart.entity.Device;
import com.backend.api.smart.repository.DeviceRepository;
import com.backend.api.smart.repository.MeasurementRepository;
import com.backend.api.wiki.entity.Article;
import com.backend.api.wiki.model.ArticleCreationDto;
import com.backend.api.wiki.repository.ArticleRepository;
import com.backend.api.wiki.service.ArticleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Who may call what, through the real security filter chain and a real database.
 */
@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Import(PostgresTestcontainersConfig.class)
@Sql(statements = "TRUNCATE TABLE measurement, device, categories, category, revision, section, article CASCADE")
class ApiAccessIntegrationTest {
    private static final String API_KEY = "test-key"; // src/test/resources/application.properties

    @MockitoBean
    private ScheduledTask scheduledTask;
    @Autowired
    private MockMvc mvc;
    @Autowired
    private ArticleService articleService;
    @Autowired
    private ArticleRepository articleRepository;
    @Autowired
    private DeviceRepository deviceRepository;
    @Autowired
    private MeasurementRepository measurementRepository;

    /** A Keycloak-style token, mapped to authorities by the application's own converter. */
    private static RequestPostProcessor user(String subject, String... realmRoles) {
        return jwt().jwt(j -> j.subject(subject).claim("realm_access", Map.of("roles", List.of(realmRoles))))
                .authorities(new KeycloakRoleConverter());
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    // --- wiki ------------------------------------------------------------------------------------------------

    @Test
    void rejectedArticleEditIsNotPersisted() throws Exception {
        String id = articleService.createArticle(new ArticleCreationDto("original", true, false), "owner").getId();

        mvc.perform(json(put("/api/v1/articles/" + id), "{\"title\":\"HIJACKED\",\"isPrivate\":false,\"isPubliclyEditable\":true}")
                        .with(user("attacker", "USER")))
                .andExpect(status().isForbidden());

        Article stored = articleRepository.findById(id).orElseThrow();
        assertThat(stored.getTitle()).isEqualTo("original");
        assertThat(stored.getIsPrivate()).isTrue();
        assertThat(stored.getIsPubliclyEditable()).isFalse();
    }

    @Test
    void ownerEditPersistsAllFields() throws Exception {
        String id = articleService.createArticle(new ArticleCreationDto("original", true, false), "owner").getId();

        mvc.perform(json(put("/api/v1/articles/" + id), "{\"title\":\"renamed\",\"isPrivate\":false,\"isPubliclyEditable\":true}")
                        .with(user("owner", "USER")))
                .andExpect(status().isOk());

        Article stored = articleRepository.findById(id).orElseThrow();
        assertThat(stored.getTitle()).isEqualTo("renamed");
        assertThat(stored.getIsPrivate()).isFalse();
        assertThat(stored.getIsPubliclyEditable()).isTrue();
    }

    @Test
    void wikiReadsArePublicAndWritesNeedSignIn() throws Exception {
        mvc.perform(get("/api/v1/articles").param("page", "0").param("pageSize", "5")).andExpect(status().isOk());
        mvc.perform(json(post("/api/v1/articles"), "{\"title\":\"t\",\"isPrivate\":false,\"isPubliclyEditable\":false}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(json(post("/api/v1/articles"), "{\"title\":\"t\",\"isPrivate\":false,\"isPubliclyEditable\":false}")
                .with(user("owner", "USER"))).andExpect(status().isOk());
    }

    @Test
    void invalidBodyIsRejectedWithFieldMessage() throws Exception {
        mvc.perform(json(post("/api/v1/articles"), "{\"title\":\" \",\"isPrivate\":false,\"isPubliclyEditable\":false}")
                        .with(user("owner", "USER")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("title: must not be blank"));
    }

    // --- devices ---------------------------------------------------------------------------------------------

    @Test
    void onlyAdminsManageDevices() throws Exception {
        mvc.perform(get("/api/v1/devices")).andExpect(status().isOk());
        mvc.perform(json(post("/api/v1/devices"), "{\"name\":\"probe\"}")).andExpect(status().isUnauthorized());
        mvc.perform(json(post("/api/v1/devices"), "{\"name\":\"probe\"}").with(user("u", "USER")))
                .andExpect(status().isForbidden());
        mvc.perform(json(post("/api/v1/devices"), "{\"name\":\"probe\"}").with(user("a", "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.measurements").doesNotExist());

        String id = deviceRepository.findAll().getFirst().getId();
        mvc.perform(delete("/api/v1/devices/" + id).with(user("u", "USER"))).andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/devices/" + id).with(user("a", "ADMIN"))).andExpect(status().isOk());
        assertThat(deviceRepository.existsById(id)).isFalse();
    }

    @Test
    void deletingDeviceDeletesItsMeasurements() throws Exception {
        Device device = deviceRepository.save(new Device("probe", true));
        postMeasurement(device.getId(), API_KEY).andExpect(status().isOk());
        postMeasurement(device.getId(), API_KEY).andExpect(status().isOk());
        assertThat(measurementRepository.count()).isEqualTo(2);

        mvc.perform(delete("/api/v1/devices/" + device.getId()).with(user("a", "ADMIN"))).andExpect(status().isOk());

        assertThat(measurementRepository.count()).isZero();
    }

    // --- measurements ----------------------------------------------------------------------------------------

    private org.springframework.test.web.servlet.ResultActions postMeasurement(String deviceId, String key) throws Exception {
        return mvc.perform(json(post("/api/v1/measurements"),
                "{\"temperature\":21.5,\"humidity\":40,\"measuredAt\":\"2026-11-28T10:00:00\",\"device\":\"" + deviceId + "\"}")
                .header("Api-Key", key));
    }

    @Test
    void measurementsNeedTheApiKeyAndAKnownDevice() throws Exception {
        Device device = deviceRepository.save(new Device("probe", true));

        postMeasurement(device.getId(), "wrong").andExpect(status().isUnauthorized());
        postMeasurement("no-such-device", API_KEY).andExpect(status().isNotFound());
        postMeasurement(device.getId(), API_KEY).andExpect(status().isOk());
        mvc.perform(json(post("/api/v1/measurements"), "{\"device\":\"" + device.getId() + "\"}").header("Api-Key", API_KEY))
                .andExpect(status().isBadRequest());

        assertThat(measurementRepository.count()).isEqualTo(1);
        mvc.perform(get("/api/v1/measurements/latest")).andExpect(status().isOk())
                .andExpect(jsonPath("$.temperature").value(21.5));
    }

    // --- actuator and CORS -----------------------------------------------------------------------------------

    @Test
    void onlyHealthIsExposed() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        mvc.perform(get("/actuator/heapdump")).andExpect(status().isUnauthorized());
        mvc.perform(get("/actuator/heapdump").with(user("u", "USER"))).andExpect(status().isForbidden());
        mvc.perform(get("/actuator/heapdump").with(user("a", "ADMIN"))).andExpect(status().isNotFound());
        mvc.perform(get("/actuator/loggers").with(user("a", "ADMIN"))).andExpect(status().isNotFound());
    }

    @Test
    void corsAllowsOnlyTheSiteOrigin() throws Exception {
        mvc.perform(options("/api/v1/articles").header("Origin", "https://samsla.org")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://samsla.org"));
        mvc.perform(options("/api/v1/articles").header("Origin", "https://evil.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}
