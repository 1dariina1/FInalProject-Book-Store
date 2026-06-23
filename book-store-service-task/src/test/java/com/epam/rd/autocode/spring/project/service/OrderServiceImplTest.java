package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order order;
    private OrderDTO orderDTO;
    private Employee employee;
    private Client client;
    private Book book;

    @BeforeEach
    void setUp() {
        order = new Order();
        orderDTO = new OrderDTO();
        orderDTO.setClientEmail("client@test.com");

        employee = new Employee(1L, "emp@test.com", "hashed", "John Doe",
                "555-1234", LocalDate.of(1990, 1, 1), Role.EMPLOYEE);

        client = new Client(1L, "client@test.com", "hashed", "Test Client", BigDecimal.valueOf(100), Role.CUSTOMER);

        book = new Book();
        book.setName("Test Book");
        book.setPrice(BigDecimal.valueOf(10.00));
    }

    @Test
    void getOrdersByClient_returnsList() {
        when(orderRepository.getOrdersByClientEmail("client@test.com")).thenReturn(List.of(order));
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);

        List<OrderDTO> result = orderService.getOrdersByClient("client@test.com");

        assertEquals(1, result.size());
    }

    @Test
    void getAllOrders_returnsList() {
        when(orderRepository.findAll()).thenReturn(List.of(order));
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);

        List<OrderDTO> result = orderService.getAllOrders();

        assertEquals(1, result.size());
    }

    @Test
    void getUnconfirmedOrders_returnsOrdersWithoutEmployee() {
        when(orderRepository.findByEmployeeIsNull()).thenReturn(List.of(order));
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);

        List<OrderDTO> result = orderService.getUnconfirmedOrders();

        assertEquals(1, result.size());
    }

    @Test
    void addOrder_returnsSavedDTO() {
        BookItemDTO itemDTO = new BookItemDTO("Test Book", 2);
        orderDTO.setBookItems(List.of(itemDTO));

        when(clientRepository.getClientByEmail("client@test.com")).thenReturn(Optional.of(client));
        when(bookRepository.getBooksByName("Test Book")).thenReturn(Optional.of(book));
        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);

        OrderDTO result = orderService.addOrder(orderDTO);

        assertNotNull(result);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void confirmOrder_success_setsEmployeeAndDeductsBalance() {
        order.setClient(client);
        order.setPrice(BigDecimal.valueOf(20));

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(employeeRepository.getEmployeeByEmail("emp@test.com")).thenReturn(Optional.of(employee));
        when(orderRepository.save(order)).thenReturn(order);
        when(clientRepository.save(client)).thenReturn(client);
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);

        orderService.confirmOrder(1L, "emp@test.com");

        assertEquals(employee, order.getEmployee());
        assertEquals(BigDecimal.valueOf(80), client.getBalance());
        verify(orderRepository).save(order);
        verify(clientRepository).save(client);
    }

    @Test
    void confirmOrder_orderNotFound_throwsNotFoundException() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> orderService.confirmOrder(99L, "emp@test.com"));
    }

    @Test
    void confirmOrder_employeeNotFound_throwsNotFoundException() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(employeeRepository.getEmployeeByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> orderService.confirmOrder(1L, "unknown@test.com"));
    }

    @Test
    void getOrdersByEmployee_returnsList() {
        when(orderRepository.getOrdersByEmployeeEmail("emp@test.com")).thenReturn(List.of(order));
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(orderDTO);

        List<OrderDTO> result = orderService.getOrdersByEmployee("emp@test.com");

        assertEquals(1, result.size());
    }

    @Test
    void addOrder_clientNotFound_throwsNotFoundException() {
        BookItemDTO itemDTO = new BookItemDTO("Test Book", 1);
        orderDTO.setBookItems(List.of(itemDTO));

        when(clientRepository.getClientByEmail("client@test.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> orderService.addOrder(orderDTO));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void addOrder_bookNotFound_throwsNotFoundException() {
        BookItemDTO itemDTO = new BookItemDTO("Unknown Book", 1);
        orderDTO.setBookItems(List.of(itemDTO));

        when(clientRepository.getClientByEmail("client@test.com")).thenReturn(Optional.of(client));
        when(bookRepository.getBooksByName("Unknown Book")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> orderService.addOrder(orderDTO));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void addOrder_insufficientBalance_throwsIllegalArgumentException() {
        BookItemDTO itemDTO = new BookItemDTO("Test Book", 20); // 20 * 10 = 200, balance is 100
        orderDTO.setBookItems(List.of(itemDTO));

        when(clientRepository.getClientByEmail("client@test.com")).thenReturn(Optional.of(client));
        when(bookRepository.getBooksByName("Test Book")).thenReturn(Optional.of(book));

        assertThrows(IllegalArgumentException.class, () -> orderService.addOrder(orderDTO));
        verify(orderRepository, never()).save(any());
    }
}
