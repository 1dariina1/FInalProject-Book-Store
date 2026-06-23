package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.AuthResponse;
import com.epam.rd.autocode.spring.project.dto.LoginRequest;
import com.epam.rd.autocode.spring.project.dto.RegisterRequest;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.PasswordNotMatchesException;
import org.springframework.security.authentication.BadCredentialsException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.security.CustomUserDetailsService;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.impl.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private ClientRepository clientRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private CustomUserDetailsService customUserDetailsService;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private UserDetails userDetails;
    private Client client;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest();
        registerRequest.setName("Test User");
        registerRequest.setEmail("test@test.com");
        registerRequest.setPassword("Password1!");
        registerRequest.setConfirmPassword("Password1!");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@test.com");
        loginRequest.setPassword("Password1!");

        userDetails = User.withUsername("test@test.com")
                .password("hashed")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                .build();

        client = new Client(1L, "test@test.com", "hashed", "Test User", BigDecimal.valueOf(100), Role.CUSTOMER);
    }

    @Test
    void register_success_returnsAuthResponse() {
        when(clientRepository.existsClientByEmail("test@test.com")).thenReturn(false);
        when(employeeRepository.existsEmployeeByEmail("test@test.com")).thenReturn(false);
        when(passwordEncoder.encode("Password1!")).thenReturn("hashed");
        when(customUserDetailsService.loadUserByUsername("test@test.com")).thenReturn(userDetails);
        when(jwtService.generateToken(userDetails)).thenReturn("jwt-token");

        AuthResponse response = authService.register(registerRequest);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("test@test.com", response.getEmail());
        assertEquals("ROLE_CUSTOMER", response.getRole());
        assertEquals("Test User", response.getName());
        verify(clientRepository).save(any(Client.class));
    }

    @Test
    void register_passwordsNotMatch_throwsPasswordNotMatchesException() {
        registerRequest.setConfirmPassword("Different1!");

        assertThrows(PasswordNotMatchesException.class, () -> authService.register(registerRequest));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void register_emailAlreadyExists_throwsAlreadyExistException() {
        when(clientRepository.existsClientByEmail("test@test.com")).thenReturn(true);

        assertThrows(AlreadyExistException.class, () -> authService.register(registerRequest));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void login_success_asClient_returnsAuthResponse() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);
        when(customUserDetailsService.loadUserByUsername("test@test.com")).thenReturn(userDetails);
        when(jwtService.generateToken(userDetails)).thenReturn("jwt-token");
        when(clientRepository.getClientByEmail("test@test.com")).thenReturn(Optional.of(client));

        AuthResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals("jwt-token", response.getToken());
        assertEquals("ROLE_CUSTOMER", response.getRole());
        assertEquals("Test User", response.getName());
    }

    @Test
    void login_success_asEmployee_returnsNameFromEmployeeRepo() {
        com.epam.rd.autocode.spring.project.model.Employee employee =
                new com.epam.rd.autocode.spring.project.model.Employee(
                        1L, "emp@test.com", "hashed", "John Employee",
                        "555-1234", java.time.LocalDate.of(1990, 1, 1), Role.EMPLOYEE);

        UserDetails empDetails = User.withUsername("emp@test.com")
                .password("hashed")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE")))
                .build();

        loginRequest.setEmail("emp@test.com");

        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(customUserDetailsService.loadUserByUsername("emp@test.com")).thenReturn(empDetails);
        when(jwtService.generateToken(empDetails)).thenReturn("emp-token");
        when(clientRepository.getClientByEmail("emp@test.com")).thenReturn(Optional.empty());
        when(employeeRepository.getEmployeeByEmail("emp@test.com")).thenReturn(Optional.of(employee));

        AuthResponse response = authService.login(loginRequest);

        assertEquals("ROLE_EMPLOYEE", response.getRole());
        assertEquals("John Employee", response.getName());
    }

    @Test
    void login_badCredentials_throwsBadCredentialsException() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));
    }
}
