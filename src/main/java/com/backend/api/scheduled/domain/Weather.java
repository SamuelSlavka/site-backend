package com.backend.api.scheduled.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "weather")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Weather {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "forecast_id")
    @JsonIgnore
    private Forecast forecast;

    @Embedded
    @JsonProperty("main")
    private Main main;

    @Embedded
    @JsonProperty("sys")
    private Sys sys;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "weather_id")
    @JsonProperty("weather")
    private List<WeatherDescription> weatherInner;

    @JsonProperty("pop")
    @Column(name = "pop")
    private Integer pop;

    @JsonProperty("dt_txt")
    @Column(name = "dt_txt")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dtTxt;

    public Weather() {}

    public Weather(Long id, Forecast forecast, Main main, Sys sys, List<WeatherDescription> weatherInner,
                   Integer pop, LocalDateTime dtTxt) {
        this.id = id;
        this.forecast = forecast;
        this.main = main;
        this.sys = sys;
        this.weatherInner = weatherInner;
        this.pop = pop;
        this.dtTxt = dtTxt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Forecast getForecast() { return forecast; }
    public void setForecast(Forecast forecast) { this.forecast = forecast; }
    public Main getMain() { return main; }
    public void setMain(Main main) { this.main = main; }
    public Sys getSys() { return sys; }
    public void setSys(Sys sys) { this.sys = sys; }
    public List<WeatherDescription> getWeatherInner() { return weatherInner; }
    public void setWeatherInner(List<WeatherDescription> weatherInner) { this.weatherInner = weatherInner; }
    public Integer getPop() { return pop; }
    public void setPop(Integer pop) { this.pop = pop; }
    public LocalDateTime getDtTxt() { return dtTxt; }
    public void setDtTxt(LocalDateTime dtTxt) { this.dtTxt = dtTxt; }

    @Embeddable
    public static class Main {
        @JsonProperty("temp")
        private Double temp;

        @JsonProperty("temp_max")
        private Double temp_max;

        @JsonProperty("temp_min")
        private Double temp_min;

        @JsonProperty("feels_like")
        private Double feels_like;

        @JsonProperty("humidity")
        private Double humidity;

        public Double getTemp() { return temp; }
        public void setTemp(Double temp) { this.temp = temp; }
        public Double getTemp_max() { return temp_max; }
        public void setTemp_max(Double temp_max) { this.temp_max = temp_max; }
        public Double getTemp_min() { return temp_min; }
        public void setTemp_min(Double temp_min) { this.temp_min = temp_min; }
        public Double getFeels_like() { return feels_like; }
        public void setFeels_like(Double feels_like) { this.feels_like = feels_like; }
        public Double getHumidity() { return humidity; }
        public void setHumidity(Double humidity) { this.humidity = humidity; }
    }

    @Embeddable
    public static class Sys {
        @JsonProperty("sunrise")
        private String sunrise;

        @JsonProperty("sunset")
        private String sunset;

        public String getSunrise() { return sunrise; }
        public void setSunrise(String sunrise) { this.sunrise = sunrise; }
        public String getSunset() { return sunset; }
        public void setSunset(String sunset) { this.sunset = sunset; }
    }
}
