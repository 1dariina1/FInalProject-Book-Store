package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.security.CustomUserDetailsService;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = OrderController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService orderService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private OrderDTO orderDTO;

    @BeforeEach
    void setUp() {
        BookItemDTO bookItem = new BookItemDTO("Test Book", 1);
        orderDTO = new OrderDTO(null, "client@test.com", null, null, BigDecimal.valueOf(19.99), List.of(bookItem));
    }

    @Test
    void getMyOrders_returnsList() throws Exception {
        when(orderService.getOrdersByClient("client@test.com")).thenReturn(List.of(orderDTO));

        mockMvc.perform(get("/api/orders/my")
                        .principal(() -> "client@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clientEmail").value("client@test.com"));
    }

    @Test
    void getAllOrders_returnsList() throws Exception {
        when(orderService.getAllOrders()).thenReturn(List.of(orderDTO));

        mockMvc.perform(get("/api/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getUnconfirmedOrders_returnsList() throws Exception {
        when(orderService.getUnconfirmedOrders()).thenReturn(List.of(orderDTO));

        mockMvc.perform(get("/api/orders/unconfirmed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void confirmOrder_returnsOk() throws Exception {
        when(orderService.confirmOrder(1L, "emp@test.com")).thenReturn(orderDTO);

        mockMvc.perform(post("/api/orders/1/confirm")
                        .principal(() -> "emp@test.com"))
                .andExpect(status().isOk());

        verify(orderService).confirmOrder(1L, "emp@test.com");
    }

    @Test
    void addOrder_validOrder_returnsCreated() throws Exception {
        when(orderService.addOrder(any(OrderDTO.class))).thenReturn(orderDTO);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderDTO))
                        .principal(() -> "client@test.com"))
                .andExpect(status().isCreated());

        verify(orderService).addOrder(any(OrderDTO.class));
    }

    @Test
    void confirmOrder_notFound_returns404() throws Exception {
        when(orderService.confirmOrder(99L, "emp@test.com"))
                .thenThrow(new NotFoundException("Order not found"));

        mockMvc.perform(post("/api/orders/99/confirm")
                        .principal(() -> "emp@test.com"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addOrder_invalidBody_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}")
                        .principal(() -> "client@test.com"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addOrder_clientNotFound_returns404() throws Exception {
        when(orderService.addOrder(any(OrderDTO.class)))
                .thenThrow(new NotFoundException("Client not found"));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(orderDTO))
                        .principal(() -> "client@test.com"))
                .andExpect(status().isNotFound());
    }
}
