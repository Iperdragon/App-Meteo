package service;

import client.WeatherApiClient;
import model.WeatherData;

public class WeatherService {

    private WeatherApiClient apiClient = new WeatherApiClient();

    public WeatherData getWeather(String city) throws Exception {

        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("La città non può essere vuota");
        }

        return apiClient.fetchWeather(city);
    }
}