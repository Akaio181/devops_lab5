package com.lab.weather.service;

import com.lab.weather.entity.Order;
import com.lab.weather.entity.User;
import com.lab.weather.repository.OrderRepository;
import com.lab.weather.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final WeatherService weatherService;

    public OrderService(UserRepository userRepository, OrderRepository orderRepository, WeatherService weatherService) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.weatherService = weatherService;
    }

    public Map<String, Object> check(String name, String city) {
        Map<String, Object> weather = weatherService.getWeather(city);
        String condition = (String) weather.get("condition");
        String product = weatherService.suggestProduct(condition);
        double temperature = (double) weather.get("temperature");
        return Map.of("name", name, "city", city, "condition", condition, "temperature", temperature, "product", product);
    }

    public Order createOrder(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Map<String, Object> weather = weatherService.getWeather(user.getCity());
        String condition = (String) weather.get("condition");

        Order order = new Order();
        order.setUser(user);
        order.setProduct(weatherService.suggestProduct(condition));
        order.setCondition(condition);
        order.setTemperature((double) weather.get("temperature"));
        return orderRepository.save(order);
    }

    public Order save(String name, String city) {
        User user = new User();
        user.setName(name);
        user.setCity(city);
        User savedUser = userRepository.save(user);

        Map<String, Object> weather = weatherService.getWeather(city);
        String condition = (String) weather.get("condition");

        Order order = new Order();
        order.setUser(savedUser);
        order.setProduct(weatherService.suggestProduct(condition));
        order.setCondition(condition);
        order.setTemperature((double) weather.get("temperature"));
        return orderRepository.save(order);
    }

    public List<Order> getAll() {
        return orderRepository.findAll();
    }
}