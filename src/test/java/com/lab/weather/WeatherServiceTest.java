package com.lab.weather;

import com.lab.weather.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WeatherServiceTest {

    @Mock RestTemplate restTemplate;

    @Test
    void getWeather_rain_returnsRainCondition() {
        Map<String, Object> fakeResponse = Map.of(
                "weather", List.of(Map.of("main", "Rain")),
                "main", Map.of("temp", 12.5)
        );
        when(restTemplate.getForObject(anyString(), eq(Map.class))).thenReturn(fakeResponse);

        WeatherService service = new WeatherService(restTemplate);
        Map<String, Object> result = service.getWeather("Almaty");

        assertEquals("rain", result.get("condition"));
        assertEquals(12.5, (double) result.get("temperature"), 0.01);
    }

    @Test
    void getWeather_timeout_throwsException() {
        when(restTemplate.getForObject(anyString(), eq(Map.class)))
                .thenThrow(new ResourceAccessException("Timeout"));

        WeatherService service = new WeatherService(restTemplate);
        assertThrows(ResourceAccessException.class, () -> service.getWeather("Almaty"));
    }

    @Test
    void getWeather_invalidData_throwsException() {
        when(restTemplate.getForObject(anyString(), eq(Map.class))).thenReturn(null);
        WeatherService service = new WeatherService(restTemplate);
        assertThrows(Exception.class, () -> service.getWeather("Almaty"));
    }

    @Test
    void suggestProduct_allConditions() {
        WeatherService service = new WeatherService(restTemplate);
        assertEquals("umbrella", service.suggestProduct("rain"));
        assertEquals("jacket", service.suggestProduct("snow"));
        assertEquals("sunglasses", service.suggestProduct("sunny"));
        assertEquals("light jacket", service.suggestProduct("cloudy"));
    }
}