package com.lab.weather.controller;

import com.lab.weather.entity.Order;
import com.lab.weather.service.OrderService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class WeatherController {

    private final OrderService orderService;

    public WeatherController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/check")
    public Map<String, Object> check(@RequestParam String name, @RequestParam String city) {
        return orderService.check(name, city);
    }

    @PostMapping("/save")
    public Order save(@RequestParam String name, @RequestParam String city) {
        return orderService.save(name, city);
    }

    @GetMapping("/orders")
    public List<Order> getAll() {
        return orderService.getAll();
    }
}