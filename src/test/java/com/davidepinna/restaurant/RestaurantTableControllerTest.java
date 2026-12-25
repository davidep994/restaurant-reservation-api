package com.davidepinna.restaurant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RestaurantTableController.class)
@WithMockUser(roles = "ADMIN")
class RestaurantTableControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RestaurantTableRepository tableRepository;

    @MockitoBean
    private ReservationRepository reservationRepository;

    @MockitoBean
    private ReservationService reservationService;

    @Test
    void getAllTablesReturnsActiveTables() throws Exception {
        RestaurantTable table = new RestaurantTable("T1", 2, TableLocation.INSIDE);
        table.setId(1L);
        when(tableRepository.findByActiveTrue()).thenReturn(List.of(table));

        mockMvc.perform(get("/api/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tableNumber").value("T1"))
                .andExpect(jsonPath("$[0].location").value("INSIDE"));
    }

    @Test
    void createDuplicateTableReturnsConflict() throws Exception {
        RestaurantTable existing = new RestaurantTable("T1", 2, TableLocation.INSIDE);
        existing.setId(1L);
        when(tableRepository.findByTableNumber("T1")).thenReturn(Optional.of(existing));

        mockMvc.perform(post("/api/tables")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"tableNumber":"T1","capacity":2,"location":"INSIDE"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteTableWithHistoryRetiresIt() throws Exception {
        RestaurantTable table = new RestaurantTable("T1", 2, TableLocation.INSIDE);
        table.setId(1L);
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));
        when(reservationRepository.existsByTableId(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/tables/1"))
                .andExpect(status().isNoContent());
    }
}