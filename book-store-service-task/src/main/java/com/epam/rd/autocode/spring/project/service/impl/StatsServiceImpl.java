package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.StatsDTO;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.BookItemRepository;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final OrderRepository orderRepository;
    private final BookItemRepository bookItemRepository;
    private final BookRepository bookRepository;
    private final ClientRepository clientRepository;

    @Override
    public StatsDTO getStats() {
        long totalOrders = orderRepository.count();
        long confirmedOrders = orderRepository.countConfirmedOrders();
        long pendingOrders = totalOrders - confirmedOrders;
        BigDecimal totalRevenue = orderRepository.getTotalRevenue();
        long totalBooks = bookRepository.count();
        long totalClients = clientRepository.count();

        List<StatsDTO.TopBookEntry> topBooks = buildTopBooks();
        List<StatsDTO.TopClientEntry> topClients = buildTopClients();
        List<StatsDTO.MonthlyEntry> monthlySales = buildMonthlySales();

        return new StatsDTO(
                totalOrders, confirmedOrders, pendingOrders,
                totalRevenue, totalBooks, totalClients,
                topBooks, topClients, monthlySales
        );
    }

    private List<StatsDTO.TopBookEntry> buildTopBooks() {
        return bookItemRepository.getTopBooksByQuantity().stream()
                .limit(5)
                .map(row -> new StatsDTO.TopBookEntry(
                        (String) row[0],
                        ((Number) row[1]).longValue()
                ))
                .collect(Collectors.toList());
    }

    private List<StatsDTO.TopClientEntry> buildTopClients() {
        return orderRepository.getTopClientsBySpending().stream()
                .limit(5)
                .map(row -> new StatsDTO.TopClientEntry(
                        (String) row[0],
                        (String) row[1],
                        (BigDecimal) row[2]
                ))
                .collect(Collectors.toList());
    }

    private List<StatsDTO.MonthlyEntry> buildMonthlySales() {
        int currentYear = LocalDateTime.now().getYear();

        Map<Integer, List<Order>> ordersByMonth = orderRepository.findAll().stream()
                .filter(o -> o.getOrderDate() != null && o.getOrderDate().getYear() == currentYear)
                .collect(Collectors.groupingBy(o -> o.getOrderDate().getMonthValue()));

        List<StatsDTO.MonthlyEntry> result = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            List<Order> orders = ordersByMonth.getOrDefault(month, List.of());
            long count = orders.size();
            BigDecimal revenue = orders.stream()
                    .map(o -> o.getPrice() != null ? o.getPrice() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            result.add(new StatsDTO.MonthlyEntry(month, count, revenue));
        }
        return result;
    }
}
