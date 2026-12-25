package com.davidepinna.restaurant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByTableIdAndReservationDateTime(Long tableId, LocalDateTime reservationDateTime);

    List<Reservation> findByReservationDateTimeBetweenOrderByReservationDateTimeAsc(
            LocalDateTime start, LocalDateTime end);

    boolean existsByTableIdAndReservationDateTimeAndIdNot(
            Long tableId, LocalDateTime reservationDateTime, Long id);
}