package com.davidepinna.restaurant;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class RestaurantTableController {

    private final RestaurantTableRepository tableRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;

    public RestaurantTableController(RestaurantTableRepository tableRepository,
                                     ReservationRepository reservationRepository,
                                     ReservationService reservationService) {
        this.tableRepository = tableRepository;
        this.reservationRepository = reservationRepository;
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<TableResponse> getAllTables() {
        return tableRepository.findByActiveTrue().stream()
                .map(TableResponse::from)
                .toList();
    }

    @GetMapping("/available")
    public List<TableResponse> getAvailableTables(
            @RequestParam LocalDateTime dateTime,
            @RequestParam int partySize) {
        return reservationService.getAvailableTables(dateTime, partySize).stream()
                .map(TableResponse::from)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TableResponse createTable(@Valid @RequestBody RestaurantTable table) {
        java.util.Optional<RestaurantTable> existing =
                tableRepository.findByTableNumber(table.getTableNumber());
        if (existing.isPresent()) {
            RestaurantTable retired = existing.get();
            if (retired.isActive()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Table number already exists");
            }
            retired.setCapacity(table.getCapacity());
            retired.setLocation(table.getLocation());
            retired.setActive(true);
            return TableResponse.from(tableRepository.save(retired));
        }
        return TableResponse.from(tableRepository.save(table));
    }

    @PutMapping("/{id}")
    public TableResponse updateTable(@PathVariable Long id,
                                     @Valid @RequestBody RestaurantTable updated) {
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Table not found"));
        if (tableRepository.existsByTableNumberAndIdNot(updated.getTableNumber(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Table number already exists");
        }
        table.setTableNumber(updated.getTableNumber());
        table.setCapacity(updated.getCapacity());
        table.setLocation(updated.getLocation());
        return TableResponse.from(tableRepository.save(table));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTable(@PathVariable Long id) {
        RestaurantTable table = tableRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Table not found"));
        if (reservationRepository.existsByTableId(id)) {
            table.setActive(false);
            tableRepository.save(table);
        } else {
            tableRepository.deleteById(id);
        }
    }
}