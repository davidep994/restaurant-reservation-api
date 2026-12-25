package com.davidepinna.restaurant;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class RestaurantTableController {

    private final RestaurantTableRepository repository;

    public RestaurantTableController(RestaurantTableRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<RestaurantTable> getAll() {
        return repository.findAll();
    }

    @PostMapping
    public RestaurantTable create(@Valid @RequestBody RestaurantTable table) {
        return repository.save(table);
    }
}