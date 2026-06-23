package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.StatsDTO;
import com.epam.rd.autocode.spring.project.security.CustomUserDetailsService;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.StatsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = StatsController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class)
class StatsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StatsService statsService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void getStats_returnsOkWithFullPayload() throws Exception {
        StatsDTO stats = new StatsDTO(
                5L, 3L, 2L, BigDecimal.valueOf(150),
                10L, 8L,
                List.of(new StatsDTO.TopBookEntry("Clean Code", 12L)),
                List.of(new StatsDTO.TopClientEntry("alice@test.com", "Alice", BigDecimal.valueOf(75))),
                List.of(new StatsDTO.MonthlyEntry(6, 3L, BigDecimal.valueOf(90)))
        );

        when(statsService.getStats()).thenReturn(stats);

        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalOrders").value(5))
                .andExpect(jsonPath("$.confirmedOrders").value(3))
                .andExpect(jsonPath("$.pendingOrders").value(2))
                .andExpect(jsonPath("$.totalRevenue").value(150))
                .andExpect(jsonPath("$.totalBooks").value(10))
                .andExpect(jsonPath("$.totalClients").value(8))
                .andExpect(jsonPath("$.topBooks[0].bookName").value("Clean Code"))
                .andExpect(jsonPath("$.topBooks[0].quantitySold").value(12))
                .andExpect(jsonPath("$.topClients[0].email").value("alice@test.com"))
                .andExpect(jsonPath("$.topClients[0].name").value("Alice"))
                .andExpect(jsonPath("$.monthlySales[0].month").value(6))
                .andExpect(jsonPath("$.monthlySales[0].ordersCount").value(3));
    }
}
