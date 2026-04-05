package com.lab.weather.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;

@Service
public class WeatherService {

    @Value("${weather.api.key}")
    private String apiKey;

    private final RestTemplate restTemplate;

    public WeatherService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Map<String, Object> getWeather(String city) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + apiKey + "&units=metric";
        Map<String, Object> response = restTemplate.getForObject(url, Map.class);

        List<Map<String, Object>> weatherList = (List<Map<String, Object>>) response.get("weather");
        String main = (String) weatherList.get(0).get("main");
        Map<String, Object> mainMap = (Map<String, Object>) response.get("main");
        double temp = ((Number) mainMap.get("temp")).doubleValue();

        String condition = switch (main.toLowerCase()) {
            case "rain", "drizzle", "thunderstorm" -> "rain";
            case "snow" -> "snow";
            case "clouds" -> "cloudy";
            default -> "sunny";
        };

        return Map.of("temperature", temp, "condition", condition);
    }

    public String suggestProduct(String condition) {
        return switch (condition) {
            case "rain" -> "umbrella";
            case "snow" -> "jacket";
            case "cloudy" -> "light jacket";
            default -> "sunglasses";
        };
    }
}