package com.lab.weather;

import com.lab.weather.entity.Order;
import com.lab.weather.entity.User;
import com.lab.weather.repository.OrderRepository;
import com.lab.weather.repository.UserRepository;
import com.lab.weather.service.OrderService;
import com.lab.weather.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock UserRepository userRepository;
    @Mock OrderRepository orderRepository;
    @Mock WeatherService weatherService;
    @InjectMocks OrderService orderService;

    @Test
    void createOrder_rain_savesUmbrella() {
        User user = new User(1L, "Alice", "Almaty");
        Order saved = new Order();
        saved.setProduct("umbrella");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(weatherService.getWeather("Almaty")).thenReturn(Map.of("condition", "rain", "temperature", 10.0));
        when(weatherService.suggestProduct("rain")).thenReturn("umbrella");
        when(orderRepository.save(any())).thenReturn(saved);

        Order result = orderService.createOrder(1L);
        assertEquals("umbrella", result.getProduct());
    }

    @Test
    void createOrder_userNotFound_throwsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> orderService.createOrder(99L));
    }
}