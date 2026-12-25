package com.davidepinna.restaurant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByTableIdAndReservationDateTimeAndStatus(
            Long tableId, LocalDateTime reservationDateTime, ReservationStatus status);

    boolean existsByTableIdAndReservationDateTimeAndIdNotAndStatus(
            Long tableId, LocalDateTime reservationDateTime, Long id, ReservationStatus status);

    List<Reservation> findByReservationDateTimeBetweenOrderByReservationDateTimeAsc(
            LocalDateTime start, LocalDateTime end);

    Page<Reservation> findByReservationDateTimeBetween(
            LocalDateTime start, LocalDateTime end, Pageable pageable);

    boolean existsByTableId(Long tableId);

    boolean existsByTableIdAndStatusAndReservationDateTimeGreaterThanAndReservationDateTimeLessThan(
            Long tableId, ReservationStatus status,
            LocalDateTime from, LocalDateTime to);

    boolean existsByTableIdAndStatusAndIdNotAndReservationDateTimeGreaterThanAndReservationDateTimeLessThan(
            Long tableId, ReservationStatus status, Long id,
            LocalDateTime from, LocalDateTime to);

    java.util.List<Reservation> findByStatusAndReservationDateTimeGreaterThanAndReservationDateTimeLessThan(
            ReservationStatus status, LocalDateTime from, LocalDateTime to);

    org.springframework.data.domain.Page<Reservation> findByGuestNameContainingIgnoreCase(
            String guestName, org.springframework.data.domain.Pageable pageable);

    java.util.List<Reservation> findByReservationDateTimeBetween(
            java.time.LocalDateTime start, java.time.LocalDateTime end);
}