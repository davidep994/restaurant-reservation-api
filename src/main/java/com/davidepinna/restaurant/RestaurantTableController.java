package com.davidepinna.restaurant;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class RestaurantTableController {

    private final RestaurantTableRepository repository;
    private final ReservationService reservationService;

    public RestaurantTableController(RestaurantTableRepository repository,
                                     ReservationService reservationService) {
        this.repository = repository;
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<RestaurantTable> getAll() {
        return repository.findAll();
    }

    @GetMapping("/available")
    public List<RestaurantTable> getAvailable(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTime,
            @RequestParam int partySize) {
        return reservationService.getAvailableTables(dateTime, partySize);
    }

    @PostMapping
    public RestaurantTable create(@Valid @RequestBody RestaurantTable table) {
        return repository.save(table);
    }
}