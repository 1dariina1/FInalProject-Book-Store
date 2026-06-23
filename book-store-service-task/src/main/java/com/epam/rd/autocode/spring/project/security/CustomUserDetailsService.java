package com.epam.rd.autocode.spring.project.security;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return employeeRepository.getEmployeeByEmail(username)
                .map(e -> buildUser(e.getEmail(), e.getPassword(), e.getRole()))
                .orElseGet(() -> clientRepository.getClientByEmail(username)
                        .map(c -> buildUser(c.getEmail(), c.getPassword(), c.getRole()))
                        .orElseThrow(()->{
                                log.warn("Failed login - user not found: {}", username);
                                return new UsernameNotFoundException("User not found: " + username);
                        }));
}
    private UserDetails buildUser(String email, String password, Role role) {
        return User.withUsername(email)
                .password(password)
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + role.name())))
                .build();
    }
}
