package com.davidepinna.restaurant;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record CreateReservationRequest(
        @NotBlank String guestName,
        @NotBlank @Email String guestEmail,
        @Min(1) @Max(20) int partySize,
        @NotNull @Future LocalDateTime reservationDateTime,
        @NotNull(message = "Table is required") Long tableId
) {
}