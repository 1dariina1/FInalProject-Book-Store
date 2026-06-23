package com.epam.rd.autocode.spring.project.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatsDTO {

    private long totalOrders;
    private long confirmedOrders;
    private long pendingOrders;
    private BigDecimal totalRevenue;
    private long totalBooks;
    private long totalClients;
    private List<TopBookEntry> topBooks;
    private List<TopClientEntry> topClients;
    private List<MonthlyEntry> monthlySales;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TopBookEntry {
        private String bookName;
        private long quantitySold;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TopClientEntry {
        private String email;
        private String name;
        private BigDecimal totalSpent;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MonthlyEntry {
        private int month;
        private long ordersCount;
        private BigDecimal revenue;
    }
}
