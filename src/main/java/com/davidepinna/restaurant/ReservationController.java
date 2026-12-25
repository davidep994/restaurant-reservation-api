package com.davidepinna.restaurant;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationRepository repository;
    private final RestaurantTableRepository tableRepository;

    public ReservationController(ReservationRepository repository, RestaurantTableRepository tableRepository) {
        this.repository = repository;
        this.tableRepository = tableRepository;
    }

    @GetMapping
    public List<Reservation> getAll() {
        return repository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody CreateReservationRequest request) {
        Reservation reservation = new Reservation(
                request.guestName(),
                request.guestEmail(),
                request.partySize(),
                request.reservationDateTime()
        );
        if (request.tableId() != null) {
            RestaurantTable table = tableRepository.findById(request.tableId())
                    .orElse(null);
            if (table == null) {
                return ResponseEntity.badRequest().body("Table not found");
            }
            if (request.partySize() > table.getCapacity()) {
                return ResponseEntity.badRequest().body("Party size exceeds table capacity");
            }
            if (repository.existsByTableIdAndReservationDateTime(table.getId(), request.reservationDateTime())) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Table already booked at this time");
            }
            reservation.setTable(table);
        }
        return ResponseEntity.ok(repository.save(reservation));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}