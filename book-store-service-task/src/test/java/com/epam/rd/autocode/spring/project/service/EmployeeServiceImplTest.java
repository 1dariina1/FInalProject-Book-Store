package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.EmployeeHasDependenciesException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeDTO employeeDTO;

    @BeforeEach
    void setUp() {
        employee = new Employee(1L, "emp@test.com", "hashed", "John Doe",
                "555-1234", LocalDate.of(1990, 1, 1), Role.EMPLOYEE);

        employeeDTO = new EmployeeDTO("emp@test.com", "Password1!", "John Doe", "555-1234", LocalDate.of(1990, 1, 1));
    }

    @Test
    void getAllEmployees_returnsList() {
        when(employeeRepository.findAll()).thenReturn(List.of(employee));
        when(modelMapper.map(employee, EmployeeDTO.class)).thenReturn(employeeDTO);

        List<EmployeeDTO> result = employeeService.getAllEmployees();

        assertEquals(1, result.size());
    }

    @Test
    void getEmployeeByEmail_found_returnsDTO() {
        when(employeeRepository.getEmployeeByEmail("emp@test.com")).thenReturn(Optional.of(employee));
        when(modelMapper.map(employee, EmployeeDTO.class)).thenReturn(employeeDTO);

        EmployeeDTO result = employeeService.getEmployeeByEmail("emp@test.com");

        assertNotNull(result);
        assertEquals("emp@test.com", result.getEmail());
    }

    @Test
    void getEmployeeByEmail_notFound_throwsNotFoundException() {
        when(employeeRepository.getEmployeeByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> employeeService.getEmployeeByEmail("unknown@test.com"));
    }

    @Test
    void addEmployee_newEmployee_returnsSavedDTO() {
        when(employeeRepository.getEmployeeByEmail(employeeDTO.getEmail())).thenReturn(Optional.empty());
        when(modelMapper.map(employeeDTO, Employee.class)).thenReturn(employee);
        when(passwordEncoder.encode(employeeDTO.getPassword())).thenReturn("hashed");
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(modelMapper.map(employee, EmployeeDTO.class)).thenReturn(employeeDTO);

        EmployeeDTO result = employeeService.addEmployee(employeeDTO);

        assertNotNull(result);
        verify(passwordEncoder).encode(employeeDTO.getPassword());
        verify(employeeRepository).save(employee);
    }

    @Test
    void addEmployee_existingEmployee_throwsAlreadyExistException() {
        when(employeeRepository.getEmployeeByEmail(employeeDTO.getEmail())).thenReturn(Optional.of(employee));

        assertThrows(AlreadyExistException.class, () -> employeeService.addEmployee(employeeDTO));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void updateEmployeeByEmail_withPassword_encodesAndSaves() {
        when(employeeRepository.getEmployeeByEmail("emp@test.com")).thenReturn(Optional.of(employee));
        when(passwordEncoder.encode("Password1!")).thenReturn("newHashed");
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(modelMapper.map(employee, EmployeeDTO.class)).thenReturn(employeeDTO);

        employeeService.updateEmployeeByEmail("emp@test.com", employeeDTO);

        verify(passwordEncoder).encode("Password1!");
        verify(employeeRepository).save(employee);
    }

    @Test
    void updateEmployeeByEmail_withoutPassword_doesNotEncodePassword() {
        employeeDTO.setPassword(null);
        when(employeeRepository.getEmployeeByEmail("emp@test.com")).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(modelMapper.map(employee, EmployeeDTO.class)).thenReturn(employeeDTO);

        employeeService.updateEmployeeByEmail("emp@test.com", employeeDTO);

        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void updateEmployeeByEmail_notFound_throwsNotFoundException() {
        when(employeeRepository.getEmployeeByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> employeeService.updateEmployeeByEmail("unknown@test.com", employeeDTO));
    }

    @Test
    void deleteEmployeeByEmail_callsRepository() {
        when(employeeRepository.getEmployeeByEmail("emp@test.com")).thenReturn(Optional.of(employee));
        when(orderRepository.getOrdersByEmployeeEmail("emp@test.com")).thenReturn(List.of());

        employeeService.deleteEmployeeByEmail("emp@test.com", false);

        verify(employeeRepository).delete(employee);
    }

    @Test
    void updateEmployeeByEmail_blankPassword_doesNotEncodePassword() {
        employeeDTO.setPassword("   ");
        when(employeeRepository.getEmployeeByEmail("emp@test.com")).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(modelMapper.map(employee, EmployeeDTO.class)).thenReturn(employeeDTO);

        employeeService.updateEmployeeByEmail("emp@test.com", employeeDTO);

        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void deleteEmployeeByEmail_notFound_throwsNotFoundException() {
        when(employeeRepository.getEmployeeByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> employeeService.deleteEmployeeByEmail("unknown@test.com", false));
        verify(employeeRepository, never()).delete(any());
    }

    @Test
    void deleteEmployeeByEmail_withOrders_throwsEmployeeHasDependenciesException() {
        Order order = mock(Order.class);
        Client client = mock(Client.class);

        when(employeeRepository.getEmployeeByEmail("emp@test.com")).thenReturn(Optional.of(employee));
        when(orderRepository.getOrdersByEmployeeEmail("emp@test.com")).thenReturn(List.of(order));
        when(order.getId()).thenReturn(1L);
        when(order.getOrderDate()).thenReturn(LocalDateTime.of(2024, 1, 1, 0, 0));
        when(order.getClient()).thenReturn(client);
        when(client.getEmail()).thenReturn("client@test.com");

        assertThrows(EmployeeHasDependenciesException.class,
                () -> employeeService.deleteEmployeeByEmail("emp@test.com", false));
        verify(employeeRepository, never()).delete(any());
    }

    @Test
    void deleteEmployeeByEmail_force_nullifiesOrdersThenDeletes() {
        Order order = mock(Order.class);

        when(employeeRepository.getEmployeeByEmail("emp@test.com")).thenReturn(Optional.of(employee));
        when(orderRepository.getOrdersByEmployeeEmail("emp@test.com")).thenReturn(List.of(order));

        employeeService.deleteEmployeeByEmail("emp@test.com", true);

        verify(order).setEmployee(null);
        verify(orderRepository).save(order);
        verify(employeeRepository).delete(employee);
    }

    @Test
    void addEmployee_nullPassword_throwsIllegalArgumentException() {
        employeeDTO.setPassword(null);
        when(employeeRepository.getEmployeeByEmail(employeeDTO.getEmail())).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> employeeService.addEmployee(employeeDTO));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void addEmployee_weakPassword_throwsIllegalArgumentException() {
        employeeDTO.setPassword("weakpassword");
        when(employeeRepository.getEmployeeByEmail(employeeDTO.getEmail())).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> employeeService.addEmployee(employeeDTO));
        verify(employeeRepository, never()).save(any());
    }
}
