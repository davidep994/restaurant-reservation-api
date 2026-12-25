package com.davidepinna.restaurant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private static final Duration RESERVATION_DURATION = Duration.ofHours(2);

    private final ReservationRepository reservationRepository;
    private final RestaurantTableRepository tableRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              RestaurantTableRepository tableRepository) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
    }

    public Page<Reservation> getAll(Pageable pageable) {
        return reservationRepository.findAll(pageable);
    }

    public Page<Reservation> getByDate(LocalDate date, Pageable pageable) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = start.plusDays(1);
        return reservationRepository
                .findByReservationDateTimeBetween(start, end, pageable);
    }

    public Reservation getById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reservation not found"));
    }

    public Reservation create(CreateReservationRequest request) {
        RestaurantTable table = findTable(request.tableId());
        checkCapacity(table, request.partySize());
        checkOverlap(table, request.reservationDateTime(), null);
        checkOpeningHours(request.reservationDateTime());

        Reservation reservation = new Reservation();
        reservation.setGuestName(request.guestName());
        reservation.setGuestEmail(request.guestEmail());
        reservation.setPartySize(request.partySize());
        reservation.setReservationDateTime(request.reservationDateTime());
        reservation.setTable(table);
        reservation.setStatus(ReservationStatus.CONFIRMED);
        return reservationRepository.save(reservation);
    }

    public Reservation update(Long id, CreateReservationRequest request) {
        Reservation reservation = getById(id);
        RestaurantTable table = findTable(request.tableId());
        checkCapacity(table, request.partySize());
        checkOverlap(table, request.reservationDateTime(), id);
        checkOpeningHours(request.reservationDateTime());

        reservation.setGuestName(request.guestName());
        reservation.setGuestEmail(request.guestEmail());
        reservation.setPartySize(request.partySize());
        reservation.setReservationDateTime(request.reservationDateTime());
        reservation.setTable(table);
        return reservationRepository.save(reservation);
    }

    public void delete(Long id) {
        Reservation reservation = getById(id);
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
    }

    public List<RestaurantTable> getAvailableTables(LocalDateTime dateTime, int partySize) {
        Set<Long> bookedTableIds = reservationRepository
                .findByStatusAndReservationDateTimeGreaterThanAndReservationDateTimeLessThan(
                        ReservationStatus.CONFIRMED,
                        dateTime.minus(RESERVATION_DURATION),
                        dateTime.plus(RESERVATION_DURATION))
                .stream()
                .map(r -> r.getTable().getId())
                .collect(Collectors.toSet());
        return tableRepository.findByActiveTrueAndCapacityGreaterThanEqualOrderByCapacityAsc(partySize)
                .stream()
                .filter(table -> !bookedTableIds.contains(table.getId()))
                .toList();
    }

    public Page<Reservation> searchByGuestName(String name, Pageable pageable) {
        return reservationRepository.findByGuestNameContainingIgnoreCase(name, pageable);
    }

    public StatsResponse getStats(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        List<Reservation> day = reservationRepository
                .findByReservationDateTimeBetween(start, start.plusDays(1));
        long covers = day.stream()
                .filter(r -> r.getStatus() == ReservationStatus.CONFIRMED
                        || r.getStatus() == ReservationStatus.ARRIVED
                        || r.getStatus() == ReservationStatus.COMPLETED)
                .mapToLong(Reservation::getPartySize)
                .sum();
        return new StatsResponse(
                day.size(),
                covers,
                countByStatus(day, ReservationStatus.ARRIVED),
                countByStatus(day, ReservationStatus.COMPLETED),
                countByStatus(day, ReservationStatus.CANCELLED),
                countByStatus(day, ReservationStatus.NO_SHOW));
    }

    private long countByStatus(List<Reservation> day, ReservationStatus status) {
        return day.stream().filter(r -> r.getStatus() == status).count();
    }

    private RestaurantTable findTable(Long tableId) {
        return tableRepository.findById(tableId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Table not found"));
    }

    private void checkCapacity(RestaurantTable table, int partySize) {
        if (partySize > table.getCapacity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Party size exceeds table capacity");
        }
    }

    private void checkOverlap(RestaurantTable table, LocalDateTime start, Long excludeId) {
        LocalDateTime from = start.minus(RESERVATION_DURATION);
        LocalDateTime to = start.plus(RESERVATION_DURATION);
        boolean overlaps = excludeId == null
                ? reservationRepository
                .existsByTableIdAndStatusAndReservationDateTimeGreaterThanAndReservationDateTimeLessThan(
                        table.getId(), ReservationStatus.CONFIRMED, from, to)
                : reservationRepository
                .existsByTableIdAndStatusAndIdNotAndReservationDateTimeGreaterThanAndReservationDateTimeLessThan(
                        table.getId(), ReservationStatus.CONFIRMED, excludeId, from, to);
        if (overlaps) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Table already booked at this time");
        }
    }

    private void checkOpeningHours(LocalDateTime start) {
        if (start.getDayOfWeek() == java.time.DayOfWeek.SUNDAY) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Restaurant is closed on Sundays");
        }
        java.time.LocalTime time = start.toLocalTime();
        boolean lunch = !time.isBefore(java.time.LocalTime.of(11, 0))
                && !time.isAfter(java.time.LocalTime.of(13, 30));
        boolean dinner = !time.isBefore(java.time.LocalTime.of(18, 0))
                && !time.isAfter(java.time.LocalTime.of(21, 30));
        if (!lunch && !dinner) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Outside booking hours: lunch 11:00-13:30, dinner 18:00-21:30, closed on Sundays");
        }
    }

    public Reservation updateStatus(Long id, ReservationStatus status) {
        Reservation reservation = getById(id);
        reservation.setStatus(status);
        return reservationRepository.save(reservation);
    }
}