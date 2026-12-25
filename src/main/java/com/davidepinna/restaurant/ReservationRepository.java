package com.davidepinna.restaurant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByTableIdAndReservationDateTimeAndStatus(
            Long tableId, LocalDateTime reservationDateTime, ReservationStatus status);

    boolean existsByTableIdAndReservationDateTimeAndIdNotAndStatus(
            Long tableId, LocalDateTime reservationDateTime, Long id, ReservationStatus status);

    List<Reservation> findByReservationDateTimeBetweenOrderByReservationDateTimeAsc(
            LocalDateTime start, LocalDateTime end);
}