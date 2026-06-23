package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.StatsDTO;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.BookItemRepository;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.impl.StatsServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatsServiceImplTest {

    @Mock private OrderRepository orderRepository;
    @Mock private BookItemRepository bookItemRepository;
    @Mock private BookRepository bookRepository;
    @Mock private ClientRepository clientRepository;

    @InjectMocks
    private StatsServiceImpl statsService;

    @Test
    void getStats_withData_returnsCorrectAggregation() {
        int year = LocalDateTime.now().getYear();

        // summary counts
        when(orderRepository.count()).thenReturn(4L);
        when(orderRepository.countConfirmedOrders()).thenReturn(3L);
        when(orderRepository.getTotalRevenue()).thenReturn(BigDecimal.valueOf(200));
        when(bookRepository.count()).thenReturn(10L);
        when(clientRepository.count()).thenReturn(6L);

        // top books
        List<Object[]> topBooks = new ArrayList<>();
        topBooks.add(new Object[]{"Clean Code", 8L});
        when(bookItemRepository.getTopBooksByQuantity()).thenReturn(topBooks);

        // top clients
        List<Object[]> topClients = new ArrayList<>();
        topClients.add(new Object[]{"alice@test.com", "Alice", BigDecimal.valueOf(100)});
        when(orderRepository.getTopClientsBySpending()).thenReturn(topClients);

        // monthly: 2 orders in March of current year (one with null price), 1 from old year, 1 with null date
        Order orderWithPrice = new Order();
        orderWithPrice.setOrderDate(LocalDateTime.of(year, 3, 10, 10, 0));
        orderWithPrice.setPrice(BigDecimal.valueOf(50));

        Order orderNullPrice = new Order();
        orderNullPrice.setOrderDate(LocalDateTime.of(year, 3, 20, 10, 0));
        orderNullPrice.setPrice(null);   // covers null-price branch → treated as ZERO

        Order orderOldYear = new Order();
        orderOldYear.setOrderDate(LocalDateTime.of(year - 1, 3, 1, 10, 0)); // filtered out by year

        Order orderNullDate = new Order();
        orderNullDate.setOrderDate(null); // filtered out by null check

        when(orderRepository.findAll())
                .thenReturn(List.of(orderWithPrice, orderNullPrice, orderOldYear, orderNullDate));

        StatsDTO stats = statsService.getStats();

        assertEquals(4L, stats.getTotalOrders());
        assertEquals(3L, stats.getConfirmedOrders());
        assertEquals(1L, stats.getPendingOrders());
        assertEquals(BigDecimal.valueOf(200), stats.getTotalRevenue());
        assertEquals(10L, stats.getTotalBooks());
        assertEquals(6L, stats.getTotalClients());

        assertEquals(1, stats.getTopBooks().size());
        assertEquals("Clean Code", stats.getTopBooks().get(0).getBookName());
        assertEquals(8L, stats.getTopBooks().get(0).getQuantitySold());

        assertEquals(1, stats.getTopClients().size());
        assertEquals("alice@test.com", stats.getTopClients().get(0).getEmail());
        assertEquals("Alice", stats.getTopClients().get(0).getName());
        assertEquals(BigDecimal.valueOf(100), stats.getTopClients().get(0).getTotalSpent());

        assertEquals(12, stats.getMonthlySales().size());
        StatsDTO.MonthlyEntry march = stats.getMonthlySales().get(2); // index 2 = month 3
        assertEquals(3, march.getMonth());
        assertEquals(2L, march.getOrdersCount());
        assertEquals(BigDecimal.valueOf(50), march.getRevenue()); // 50 + 0 (null treated as zero)

        // All other months should be empty
        stats.getMonthlySales().stream()
                .filter(m -> m.getMonth() != 3)
                .forEach(m -> {
                    assertEquals(0L, m.getOrdersCount());
                    assertEquals(BigDecimal.ZERO, m.getRevenue());
                });
    }

    @Test
    void getStats_emptyRepositories_returnsZeroesAndEmptyLists() {
        when(orderRepository.count()).thenReturn(0L);
        when(orderRepository.countConfirmedOrders()).thenReturn(0L);
        when(orderRepository.getTotalRevenue()).thenReturn(BigDecimal.ZERO);
        when(bookRepository.count()).thenReturn(0L);
        when(clientRepository.count()).thenReturn(0L);
        when(bookItemRepository.getTopBooksByQuantity()).thenReturn(List.of());
        when(orderRepository.getTopClientsBySpending()).thenReturn(List.of());
        when(orderRepository.findAll()).thenReturn(List.of());

        StatsDTO stats = statsService.getStats();

        assertEquals(0L, stats.getTotalOrders());
        assertEquals(0L, stats.getConfirmedOrders());
        assertEquals(0L, stats.getPendingOrders());
        assertTrue(stats.getTopBooks().isEmpty());
        assertTrue(stats.getTopClients().isEmpty());
        assertEquals(12, stats.getMonthlySales().size());
        stats.getMonthlySales().forEach(m -> assertEquals(BigDecimal.ZERO, m.getRevenue()));
    }
}
