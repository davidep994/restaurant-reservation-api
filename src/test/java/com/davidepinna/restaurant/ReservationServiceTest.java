package com.davidepinna.restaurant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository repository;

    @Mock
    private RestaurantTableRepository tableRepository;

    @InjectMocks
    private ReservationService service;

    private final LocalDateTime dateTime = LocalDateTime.of(2027, 1, 15, 20, 0);

    @Test
    void create_savesReservation_whenTableHasCapacity() {
        RestaurantTable table = new RestaurantTable("T1", 2, TableLocation.WINDOW);
        table.setId(1L);
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(repository.existsByTableIdAndStatusAndReservationDateTimeGreaterThanAndReservationDateTimeLessThan(
                1L, ReservationStatus.CONFIRMED, dateTime.minusHours(2), dateTime.plusHours(2))).thenReturn(false);
        when(repository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CreateReservationRequest request = new CreateReservationRequest(
                "Davide Pinna", "davide@example.com", 2, dateTime, 1L);

        Reservation result = service.create(request);

        assertEquals("Davide Pinna", result.getGuestName());
        assertEquals(table, result.getTable());
        verify(repository).save(any(Reservation.class));
    }

    @Test
    void create_throws_whenPartyExceedsCapacity() {
        RestaurantTable table = new RestaurantTable("T1", 2, TableLocation.WINDOW);
        table.setId(1L);
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

        CreateReservationRequest request = new CreateReservationRequest(
                "Troppi", "troppi@example.com", 4, dateTime, 1L);

        assertThrows(ResponseStatusException.class, () -> service.create(request));
        verify(repository, never()).save(any());
    }

    @Test
    void create_throws_whenTableAlreadyBooked() {
        RestaurantTable table = new RestaurantTable("T1", 2, TableLocation.WINDOW);
        table.setId(1L);
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(repository.existsByTableIdAndStatusAndReservationDateTimeGreaterThanAndReservationDateTimeLessThan(
                1L, ReservationStatus.CONFIRMED, dateTime.minusHours(2), dateTime.plusHours(2))).thenReturn(true);

        CreateReservationRequest request = new CreateReservationRequest(
                "Doppio", "doppio@example.com", 2, dateTime, 1L);

        assertThrows(ResponseStatusException.class, () -> service.create(request));
        verify(repository, never()).save(any());
    }

    @Test
    void create_throws_whenTableNotFound() {
        when(tableRepository.findById(99L)).thenReturn(Optional.empty());

        CreateReservationRequest request = new CreateReservationRequest(
                "Nessuno", "nessuno@example.com", 2, dateTime, 99L);

        assertThrows(ResponseStatusException.class, () -> service.create(request));
        verify(repository, never()).save(any());
    }
}