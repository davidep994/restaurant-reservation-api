package com.davidepinna.restaurant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;


import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WithMockUser(roles = "ADMIN")
@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReservationService service;

    @Test
    void getAll_returnsReservations() throws Exception {
        Reservation reservation = new Reservation(
                "Davide Pinna", "davide@example.com", 2,
                LocalDateTime.of(2026, 12, 31, 20, 0));
        when(service.getAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(reservation)));

        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].guestName").value("Davide Pinna"))
                .andExpect(jsonPath("$.content[0].partySize").value(2))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void create_returns201_whenRequestIsValid() throws Exception {
        Reservation reservation = new Reservation(
                "Davide Pinna", "davide@example.com", 2,
                LocalDateTime.of(2026, 12, 31, 20, 0));
        reservation.setId(1L);
        when(service.create(any(CreateReservationRequest.class))).thenReturn(reservation);

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "guestName": "Davide Pinna",
                                  "guestEmail": "davide@example.com",
                                  "partySize": 2,
                                  "reservationDateTime": "2026-12-31T20:00:00",
                                  "tableId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void create_returns400_whenPartySizeIsZero() throws Exception {
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "guestName": "Test",
                                  "guestEmail": "test@example.com",
                                  "partySize": 0,
                                  "reservationDateTime": "2026-12-31T20:00:00",
                                  "tableId": 1
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}