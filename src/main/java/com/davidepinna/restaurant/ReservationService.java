package com.davidepinna.restaurant;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository repository;
    private final RestaurantTableRepository tableRepository;

    public ReservationService(ReservationRepository repository,
                              RestaurantTableRepository tableRepository) {
        this.repository = repository;
        this.tableRepository = tableRepository;
    }

    public Page<Reservation> getAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public Page<Reservation> getByDate(LocalDate date, Pageable pageable) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return repository.findByReservationDateTimeBetween(start, end, pageable);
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
            if (repository.existsByTableIdAndReservationDateTimeAndStatus(
                    table.getId(), request.reservationDateTime(), ReservationStatus.CONFIRMED)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Table already booked at this time");
            }
            reservation.setTable(table);
        }
        return repository.save(reservation);
    }

    public Reservation update(Long id, CreateReservationRequest request) {
        Reservation reservation = getById(id);
        reservation.setGuestName(request.guestName());
        reservation.setGuestEmail(request.guestEmail());
        reservation.setPartySize(request.partySize());
        reservation.setReservationDateTime(request.reservationDateTime());
        if (request.tableId() != null) {
            RestaurantTable table = tableRepository.findById(request.tableId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Table not found"));
            if (request.partySize() > table.getCapacity()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Party size exceeds table capacity");
            }
            if (repository.existsByTableIdAndReservationDateTimeAndIdNotAndStatus(
                    table.getId(), request.reservationDateTime(), id, ReservationStatus.CONFIRMED)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Table already booked at this time");
            }
            reservation.setTable(table);
        } else {
            reservation.setTable(null);
        }
        return repository.save(reservation);
    }

    public void delete(Long id) {
        Reservation reservation = getById(id);
        reservation.setStatus(ReservationStatus.CANCELLED);
        repository.save(reservation);
    }

    public List<RestaurantTable> getAvailableTables(LocalDateTime dateTime, int partySize) {
        return tableRepository.findByCapacityGreaterThanEqualOrderByCapacityAsc(partySize)
                .stream()
                .filter(table -> !repository.existsByTableIdAndReservationDateTimeAndStatus(
                        table.getId(), dateTime, ReservationStatus.CONFIRMED))
                .toList();
    }
}