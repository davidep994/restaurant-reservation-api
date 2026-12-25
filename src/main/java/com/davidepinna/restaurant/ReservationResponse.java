package com.davidepinna.restaurant;

import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        String guestName,
        String guestEmail,
        int partySize,
        LocalDateTime reservationDateTime,
        ReservationStatus status,
        TableResponse table
) {
    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getGuestName(),
                reservation.getGuestEmail(),
                reservation.getPartySize(),
                reservation.getReservationDateTime(),
                reservation.getStatus(),
                reservation.getTable() != null ? TableResponse.from(reservation.getTable()) : null
        );
    }
}