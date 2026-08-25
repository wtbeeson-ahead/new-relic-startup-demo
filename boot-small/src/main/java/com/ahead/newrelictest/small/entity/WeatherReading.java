package com.ahead.newrelictest.small.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "weather_readings", indexes = {
		@Index(name = "idx_weather_city", columnList = "city_id"),
		@Index(name = "idx_weather_timestamp", columnList = "timestamp")
})
public class WeatherReading {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "city_id", nullable = false)
	private City city;

	@Column(nullable = false)
	private Double temperatureCelsius;

	@Column(nullable = false)
	private Integer humidity;

	@Column(nullable = false)
	private Double pressureHpa;

	@Column(nullable = false)
	private Double windSpeedKmh;

	private Integer windDirectionDegrees;

	@Column(nullable = false)
	private String conditions;

	private String description;

	@Column(nullable = false)
	private Instant timestamp;

	public WeatherReading() {
	}

	public WeatherReading(City city, Double temperatureCelsius, Integer humidity, Double pressureHpa,
			Double windSpeedKmh, Integer windDirectionDegrees, String conditions,
			String description, Instant timestamp) {
		this.city = city;
		this.temperatureCelsius = temperatureCelsius;
		this.humidity = humidity;
		this.pressureHpa = pressureHpa;
		this.windSpeedKmh = windSpeedKmh;
		this.windDirectionDegrees = windDirectionDegrees;
		this.conditions = conditions;
		this.description = description;
		this.timestamp = timestamp;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public City getCity() {
		return city;
	}

	public void setCity(City city) {
		this.city = city;
	}

	public Double getTemperatureCelsius() {
		return temperatureCelsius;
	}

	public void setTemperatureCelsius(Double temperatureCelsius) {
		this.temperatureCelsius = temperatureCelsius;
	}

	public Integer getHumidity() {
		return humidity;
	}

	public void setHumidity(Integer humidity) {
		this.humidity = humidity;
	}

	public Double getPressureHpa() {
		return pressureHpa;
	}

	public void setPressureHpa(Double pressureHpa) {
		this.pressureHpa = pressureHpa;
	}

	public Double getWindSpeedKmh() {
		return windSpeedKmh;
	}

	public void setWindSpeedKmh(Double windSpeedKmh) {
		this.windSpeedKmh = windSpeedKmh;
	}

	public Integer getWindDirectionDegrees() {
		return windDirectionDegrees;
	}

	public void setWindDirectionDegrees(Integer windDirectionDegrees) {
		this.windDirectionDegrees = windDirectionDegrees;
	}

	public String getConditions() {
		return conditions;
	}

	public void setConditions(String conditions) {
		this.conditions = conditions;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Instant getTimestamp() {
		return timestamp;
	}

	public void setTimestamp(Instant timestamp) {
		this.timestamp = timestamp;
	}
}
