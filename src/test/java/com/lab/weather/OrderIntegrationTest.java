package com.lab.weather;

import com.lab.weather.entity.Order;
import com.lab.weather.entity.User;
import com.lab.weather.repository.OrderRepository;
import com.lab.weather.repository.UserRepository;
import com.lab.weather.service.OrderService;
import com.lab.weather.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class OrderIntegrationTest {

    @Autowired OrderService orderService;
    @Autowired UserRepository userRepository;
    @Autowired OrderRepository orderRepository;
    @MockBean WeatherService weatherService;

    @Test
    void createOrder_savedInDatabase() {
        User user = new User();
        user.setName("Bob");
        user.setCity("Almaty");
        User saved = userRepository.save(user);

        when(weatherService.getWeather("Almaty")).thenReturn(Map.of("condition", "snow", "temperature", -10.0));
        when(weatherService.suggestProduct("snow")).thenReturn("jacket");

        Order result = orderService.createOrder(saved.getId());

        assertNotNull(result.getId());
        assertEquals("jacket", result.getProduct());
        assertTrue(orderRepository.findById(result.getId()).isPresent());
    }
}