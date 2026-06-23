package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> getOrdersByClientEmail(String clientEmail);
    List<Order> getOrdersByEmployeeEmail(String employeeEmail);
    List<Order> findByEmployeeIsNull();

    @Query("SELECT COALESCE(SUM(o.price), 0) FROM Order o WHERE o.employee IS NOT NULL")
    BigDecimal getTotalRevenue();

    @Query("SELECT COUNT(o) FROM Order o WHERE o.employee IS NOT NULL")
    long countConfirmedOrders();

    @Query("SELECT o.client.email, o.client.name, SUM(o.price) " +
           "FROM Order o " +
           "GROUP BY o.client.email, o.client.name " +
           "ORDER BY SUM(o.price) DESC")
    List<Object[]> getTopClientsBySpending();
}
