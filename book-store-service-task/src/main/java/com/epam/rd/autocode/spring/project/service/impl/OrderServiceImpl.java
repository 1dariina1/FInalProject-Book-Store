package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

    @Override
    public List<OrderDTO> getOrdersByClient(String clientEmail) {
        return orderRepository.getOrdersByClientEmail(clientEmail)
                .stream()
                .map(order -> modelMapper.map(order, OrderDTO.class))
                .toList();
    }

    @Override
    public List<OrderDTO> getOrdersByEmployee(String employeeEmail) {
        return orderRepository.getOrdersByEmployeeEmail(employeeEmail)
                .stream()
                .map(order -> modelMapper.map(order, OrderDTO.class))
                .toList();
    }

    @Override
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(order -> modelMapper.map(order, OrderDTO.class))
                .toList();
    }

    @Override
    public List<OrderDTO> getUnconfirmedOrders() {
        return orderRepository.findByEmployeeIsNull()
                .stream()
                .map(order -> modelMapper.map(order, OrderDTO.class))
                .toList();
    }

    @Override
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public OrderDTO confirmOrder(Long id, String employeeEmail) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        Employee employee = employeeRepository.getEmployeeByEmail(employeeEmail)
                .orElseThrow(() -> new NotFoundException("Employee not found"));
        order.setEmployee(employee);
        Order saved = orderRepository.save(order);
        Client client = saved.getClient();
        client.setBalance(client.getBalance().subtract(saved.getPrice()));
        clientRepository.save(client);
        return modelMapper.map(saved, OrderDTO.class);
    }

    @Override
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderDTO addOrder(OrderDTO orderDTO) {
        Client client = clientRepository.getClientByEmail(orderDTO.getClientEmail())
                .orElseThrow(() -> new NotFoundException("Client not found"));

        Order order = new Order();
        order.setClient(client);
        order.setOrderDate(LocalDateTime.now());

        List<BookItem> items = orderDTO.getBookItems().stream().map(itemDTO -> {
            Book book = bookRepository.getBooksByName(itemDTO.getBookName())
                    .orElseThrow(() -> new NotFoundException("Book not found: " + itemDTO.getBookName()));
            BookItem item = new BookItem();
            item.setBook(book);
            item.setQuantity(itemDTO.getQuantity());
            item.setOrder(order);
            return item;
        }).toList();

        order.setBookItems(items);

        BigDecimal totalPrice = items.stream()
                .map(i -> i.getBook().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (client.getBalance().compareTo(totalPrice) < 0) {
            throw new IllegalArgumentException(
                    "Insufficient balance. Required: " + totalPrice + ", available: " + client.getBalance());
        }

        order.setPrice(totalPrice);

        Order saved = orderRepository.save(order);
        return modelMapper.map(saved, OrderDTO.class);
    }
}
