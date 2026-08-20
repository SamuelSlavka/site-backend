package com.backend.api.scheduled.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "forecast")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Forecast {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "forecast_id")
    @JsonProperty("list")
    private List<Weather> list;

    public Forecast() {}

    public Forecast(Long id, List<Weather> list) {
        this.id = id;
        this.list = list;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public List<Weather> getList() { return list; }
    public void setList(List<Weather> list) { this.list = list; }
}
