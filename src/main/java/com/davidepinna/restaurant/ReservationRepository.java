package com.davidepinna.restaurant;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByTableIdAndReservationDateTime(Long tableId, LocalDateTime reservationDateTime);
}