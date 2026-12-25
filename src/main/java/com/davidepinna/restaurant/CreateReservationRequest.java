package com.davidepinna.restaurant;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateReservationRequest(
        @NotBlank(message = "Guest name is required") String guestName,
        @NotBlank(message = "Guest email is required")
        @Email(message = "Guest email must be a valid email address") String guestEmail,
        @Min(value = 1, message = "Party size must be at least 1")
        @Max(value = 20, message = "Party size must be at most 20") int partySize,
        @NotNull(message = "Reservation date and time is required")
        @Future(message = "Reservation date and time must be in the future") LocalDateTime reservationDateTime,
        @NotNull(message = "Table is required") Long tableId
) {
}