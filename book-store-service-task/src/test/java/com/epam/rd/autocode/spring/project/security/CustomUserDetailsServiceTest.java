package com.epam.rd.autocode.spring.project.security;

import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock private ClientRepository clientRepository;
    @Mock private EmployeeRepository employeeRepository;

    @InjectMocks private CustomUserDetailsService service;

    @Test
    void loadUserByUsername_employeeFound() {
        Employee employee = new Employee(1L, "emp@test.com", "pwd", "Emp",
                "555", LocalDate.of(1990, 1, 1), Role.EMPLOYEE);
        when(employeeRepository.getEmployeeByEmail("emp@test.com"))
                .thenReturn(Optional.of(employee));

        UserDetails details = service.loadUserByUsername("emp@test.com");

        assertEquals("emp@test.com", details.getUsername());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_EMPLOYEE")));
    }

    @Test
    void loadUserByUsername_clientFoundWhenNoEmployee() {
        Client client = new Client(2L, "cli@test.com", "pwd", "Cli",
                BigDecimal.TEN, Role.CUSTOMER);
        when(employeeRepository.getEmployeeByEmail("cli@test.com"))
                .thenReturn(Optional.empty());
        when(clientRepository.getClientByEmail("cli@test.com"))
                .thenReturn(Optional.of(client));

        UserDetails details = service.loadUserByUsername("cli@test.com");

        assertEquals("cli@test.com", details.getUsername());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER")));
    }

    @Test
    void loadUserByUsername_notFound_throws() {
        when(employeeRepository.getEmployeeByEmail("none@test.com"))
                .thenReturn(Optional.empty());
        when(clientRepository.getClientByEmail("none@test.com"))
                .thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> service.loadUserByUsername("none@test.com"));
    }
}
