package com.epam.rd.autocode.spring.project.conf;

import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock private EmployeeRepository employeeRepository;
    @Mock private ClientRepository clientRepository;
    @Mock private BookRepository bookRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private DataInitializer dataInitializer;

    @Test
    void initialize_seedsEverything_whenDatabaseEmpty() {
        // admin absent -> seedAdminIfAbsent saves admin
        when(employeeRepository.getEmployeeByEmail("admin@bookstore.com"))
                .thenReturn(Optional.empty());
        // counts == 0/<=1 -> proceed to saveAll branches
        when(employeeRepository.count()).thenReturn(0L);
        when(clientRepository.count()).thenReturn(0L);
        when(bookRepository.count()).thenReturn(0L);
        when(passwordEncoder.encode(anyString())).thenReturn("$2a$encoded");

        // encodePasswords: entities with raw passwords -> encode + save branch
        Employee rawEmployee = new Employee(1L, "raw@e.com", "rawPassword", "Raw",
                "555", LocalDate.of(1990, 1, 1), Role.EMPLOYEE);
        Client rawClient = new Client(2L, "raw@c.com", "rawPassword", "RawC",
                BigDecimal.TEN, Role.CUSTOMER);
        when(employeeRepository.findAll()).thenReturn(List.of(rawEmployee));
        when(clientRepository.findAll()).thenReturn(List.of(rawClient));

        dataInitializer.initialize();

        verify(employeeRepository, atLeastOnce()).save(any(Employee.class)); // admin + re-encoded
        verify(employeeRepository).saveAll(anyList());
        verify(clientRepository).saveAll(anyList());
        verify(bookRepository).saveAll(anyList());
        // raw passwords get re-encoded and saved
        verify(employeeRepository, atLeastOnce()).save(rawEmployee);
        verify(clientRepository).save(rawClient);
    }

    @Test
    void initialize_skipsSeeding_whenDataAlreadyPresent() {
        // admin present -> seedAdminIfAbsent returns early
        when(employeeRepository.getEmployeeByEmail("admin@bookstore.com"))
                .thenReturn(Optional.of(new Employee()));
        // counts above thresholds -> early returns
        when(employeeRepository.count()).thenReturn(5L);
        when(clientRepository.count()).thenReturn(5L);
        when(bookRepository.count()).thenReturn(5L);

        // encodePasswords: already-encoded passwords -> inner branch skipped
        Employee encEmployee = new Employee(1L, "e@e.com", "$2a$alreadyEncoded", "E",
                "555", LocalDate.of(1990, 1, 1), Role.EMPLOYEE);
        Client encClient = new Client(2L, "c@c.com", "$2a$alreadyEncoded", "C",
                BigDecimal.TEN, Role.CUSTOMER);
        when(employeeRepository.findAll()).thenReturn(List.of(encEmployee));
        when(clientRepository.findAll()).thenReturn(List.of(encClient));

        dataInitializer.initialize();

        verify(employeeRepository, never()).save(any());
        verify(employeeRepository, never()).saveAll(anyList());
        verify(clientRepository, never()).saveAll(anyList());
        verify(bookRepository, never()).saveAll(anyList());
        verify(clientRepository, never()).save(any());
    }
}
