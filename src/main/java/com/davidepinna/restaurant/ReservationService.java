package com.davidepinna.restaurant;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository repository;
    private final RestaurantTableRepository tableRepository;

    public ReservationService(ReservationRepository repository, RestaurantTableRepository tableRepository) {
        this.repository = repository;
        this.tableRepository = tableRepository;
    }

    public List<Reservation> getAll() {
        return repository.findAll();
    }

    public Reservation getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
    }

    public Reservation create(CreateReservationRequest request) {
        Reservation reservation = new Reservation(
                request.guestName(),
                request.guestEmail(),
                request.partySize(),
                request.reservationDateTime()
        );
        if (request.tableId() != null) {
            RestaurantTable table = tableRepository.findById(request.tableId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Table not found"));
            if (request.partySize() > table.getCapacity()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Party size exceeds table capacity");
            }
            if (repository.existsByTableIdAndReservationDateTime(table.getId(), request.reservationDateTime())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Table already booked at this time");
            }
            reservation.setTable(table);
        }
        return repository.save(reservation);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found");
        }
        repository.deleteById(id);
    }
}