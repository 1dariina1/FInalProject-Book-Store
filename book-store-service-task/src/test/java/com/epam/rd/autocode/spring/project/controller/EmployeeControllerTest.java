package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.EmployeeHasDependenciesException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.security.CustomUserDetailsService;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = EmployeeController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private EmployeeService employeeService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private EmployeeDTO employeeDTO;

    @BeforeEach
    void setUp() {
        employeeDTO = new EmployeeDTO("emp@test.com", "password123", "John Doe",
                "555-1234", LocalDate.of(1990, 1, 1));
    }

    @Test
    void getAllEmployees_returnsList() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of(employeeDTO));

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("emp@test.com"));
    }

    @Test
    void getEmployeeByEmail_returnsEmployee() throws Exception {
        when(employeeService.getEmployeeByEmail("emp@test.com")).thenReturn(employeeDTO);

        mockMvc.perform(get("/api/employees/emp@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Doe"));
    }

    @Test
    void addEmployee_validEmployee_returnsCreated() throws Exception {
        when(employeeService.addEmployee(any(EmployeeDTO.class))).thenReturn(employeeDTO);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employeeDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("emp@test.com"));
    }

    @Test
    void updateEmployee_returnsUpdatedEmployee() throws Exception {
        when(employeeService.updateEmployeeByEmail(eq("emp@test.com"), any(EmployeeDTO.class))).thenReturn(employeeDTO);

        mockMvc.perform(put("/api/employees/emp@test.com")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employeeDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("John Doe"));
    }

    @Test
    void deleteEmployee_returnsNoContent() throws Exception {
        doNothing().when(employeeService).deleteEmployeeByEmail(eq("emp@test.com"), eq(false));

        mockMvc.perform(delete("/api/employees/emp@test.com"))
                .andExpect(status().isNoContent());

        verify(employeeService).deleteEmployeeByEmail("emp@test.com", false);
    }

    @Test
    void getEmployeeByEmail_notFound_returns404() throws Exception {
        when(employeeService.getEmployeeByEmail("unknown@test.com"))
                .thenThrow(new NotFoundException("Employee not found"));

        mockMvc.perform(get("/api/employees/unknown@test.com"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addEmployee_invalidBody_returnsBadRequest() throws Exception {
        EmployeeDTO invalid = new EmployeeDTO();

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addEmployee_weakPassword_returnsBadRequest() throws Exception {
        when(employeeService.addEmployee(any(EmployeeDTO.class)))
                .thenThrow(new IllegalArgumentException("Password does not meet complexity requirements"));

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employeeDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Password does not meet complexity requirements"));
    }

    @Test
    void deleteEmployee_withDependencies_returnsConflict() throws Exception {
        doThrow(new EmployeeHasDependenciesException("Employee has dependencies",
                List.of(Map.of("orderId", 1L, "orderDate", "2024-01-01", "clientEmail", "c@test.com"))))
                .when(employeeService).deleteEmployeeByEmail(eq("emp@test.com"), eq(false));

        mockMvc.perform(delete("/api/employees/emp@test.com"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.dependencies").isArray());
    }
}
