package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.security.CustomUserDetailsService;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.ClientService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = ClientController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ClientService clientService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private ClientDTO clientDTO;

    @BeforeEach
    void setUp() {
        clientDTO = new ClientDTO("client@test.com", null, "Test Client", BigDecimal.valueOf(100), false);
    }

    @Test
    void getAllClients_returnsList() throws Exception {
        when(clientService.getAllClients()).thenReturn(List.of(clientDTO));

        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("client@test.com"));
    }

    @Test
    void getMyProfile_returnsProfile() throws Exception {
        when(clientService.getMyProfile("client@test.com")).thenReturn(clientDTO);

        mockMvc.perform(get("/api/clients/me")
                        .principal(() -> "client@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Client"));
    }

    @Test
    void updateMyProfile_returnsUpdated() throws Exception {
        when(clientService.updateMyProfile(eq("client@test.com"), any(ClientDTO.class))).thenReturn(clientDTO);

        mockMvc.perform(put("/api/clients/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clientDTO))
                        .principal(() -> "client@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("client@test.com"));
    }

    @Test
    void deleteMyAccount_returnsNoContent() throws Exception {
        doNothing().when(clientService).deleteMyAccount("client@test.com");

        mockMvc.perform(delete("/api/clients/me")
                        .principal(() -> "client@test.com"))
                .andExpect(status().isNoContent());

        verify(clientService).deleteMyAccount("client@test.com");
    }

    @Test
    void blockClient_returnsOk() throws Exception {
        doNothing().when(clientService).blockClient("client@test.com");

        mockMvc.perform(post("/api/clients/client@test.com/block"))
                .andExpect(status().isOk());

        verify(clientService).blockClient("client@test.com");
    }

    @Test
    void unblockClient_returnsOk() throws Exception {
        doNothing().when(clientService).unblockClient("client@test.com");

        mockMvc.perform(post("/api/clients/client@test.com/unblock"))
                .andExpect(status().isOk());

        verify(clientService).unblockClient("client@test.com");
    }

    @Test
    void deleteClientByEmail_returnsNoContent() throws Exception {
        doNothing().when(clientService).deleteClientByEmail("client@test.com");

        mockMvc.perform(delete("/api/clients/client@test.com"))
                .andExpect(status().isNoContent());
    }

    @Test
    void getClientByEmail_returnsClient() throws Exception {
        when(clientService.getClientByEmail("client@test.com")).thenReturn(clientDTO);

        mockMvc.perform(get("/api/clients/client@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("client@test.com"));
    }

    @Test
    void updateClientByEmail_returnsUpdated() throws Exception {
        when(clientService.updateClientByEmail(eq("client@test.com"), any(ClientDTO.class))).thenReturn(clientDTO);

        mockMvc.perform(put("/api/clients/client@test.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clientDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("client@test.com"));
    }

    @Test
    void addClient_validClient_returnsCreated() throws Exception {
        when(clientService.addClient(any(ClientDTO.class))).thenReturn(clientDTO);

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clientDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("client@test.com"));
    }

    @Test
    void addClient_duplicate_returnsConflict() throws Exception {
        when(clientService.addClient(any(ClientDTO.class)))
                .thenThrow(new AlreadyExistException("Client already exists"));

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clientDTO)))
                .andExpect(status().isConflict());
    }

    @Test
    void getClientByEmail_notFound_returns404() throws Exception {
        when(clientService.getClientByEmail("unknown@test.com"))
                .thenThrow(new NotFoundException("Client not found"));

        mockMvc.perform(get("/api/clients/unknown@test.com"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addClient_invalidBody_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateClientByEmail_notFound_returns404() throws Exception {
        when(clientService.updateClientByEmail(eq("unknown@test.com"), any(ClientDTO.class)))
                .thenThrow(new NotFoundException("Client not found"));

        mockMvc.perform(put("/api/clients/unknown@test.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clientDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void blockClient_notFound_returns404() throws Exception {
        doThrow(new NotFoundException("Client not found"))
                .when(clientService).blockClient("unknown@test.com");

        mockMvc.perform(post("/api/clients/unknown@test.com/block"))
                .andExpect(status().isNotFound());
    }

    @Test
    void unblockClient_notFound_returns404() throws Exception {
        doThrow(new NotFoundException("Client not found"))
                .when(clientService).unblockClient("unknown@test.com");

        mockMvc.perform(post("/api/clients/unknown@test.com/unblock"))
                .andExpect(status().isNotFound());
    }
}
