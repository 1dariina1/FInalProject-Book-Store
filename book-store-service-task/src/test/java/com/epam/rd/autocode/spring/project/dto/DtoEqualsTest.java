package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.dto.StatsDTO;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercises equals / hashCode / toString of the Lombok @Data DTOs so that
 * every generated method is covered.
 */
class DtoEqualsTest {

    private static <T> void assertContract(T a, T equal, T different) {
        assertEquals(a, a);
        assertEquals(a, equal);
        assertEquals(a.hashCode(), equal.hashCode());
        assertNotEquals(a, different);
        assertNotEquals(a, null);
        assertNotEquals(a, "string");
        assertNotNull(a.toString());
    }

    @Test
    void bookDTO() {
        BookDTO a = new BookDTO("n", "g", AgeGroup.ADULT, new BigDecimal("1.0"),
                LocalDate.of(2020, 1, 1), "auth", 10, "ch", "desc", Language.ENGLISH);
        BookDTO equal = new BookDTO("n", "g", AgeGroup.ADULT, new BigDecimal("1.0"),
                LocalDate.of(2020, 1, 1), "auth", 10, "ch", "desc", Language.ENGLISH);
        assertContract(a, equal, new BookDTO());
    }

    @Test
    void bookItemDTO() {
        BookItemDTO a = new BookItemDTO("book", 2);
        BookItemDTO equal = new BookItemDTO("book", 2);
        assertContract(a, equal, new BookItemDTO("other", 9));
    }

    @Test
    void clientDTO() {
        ClientDTO a = new ClientDTO("e@e.com", "pwd", "name", BigDecimal.TEN, false);
        ClientDTO equal = new ClientDTO("e@e.com", "pwd", "name", BigDecimal.TEN, false);
        assertContract(a, equal, new ClientDTO("x", "x", "x", BigDecimal.ONE, true));
    }

    @Test
    void employeeDTO() {
        EmployeeDTO a = new EmployeeDTO("e@e.com", "pwd", "name", "555", LocalDate.of(1990, 1, 1));
        EmployeeDTO equal = new EmployeeDTO("e@e.com", "pwd", "name", "555", LocalDate.of(1990, 1, 1));
        assertContract(a, equal, new EmployeeDTO("x", "x", "x", "x", LocalDate.of(2000, 1, 1)));
    }

    @Test
    void orderDTO() {
        LocalDateTime when = LocalDateTime.of(2020, 1, 1, 10, 0);
        List<BookItemDTO> items = List.of(new BookItemDTO("book", 1));
        OrderDTO a = new OrderDTO(1L, "c@c.com", "emp@e.com", when, new BigDecimal("5.0"), items);
        OrderDTO equal = new OrderDTO(1L, "c@c.com", "emp@e.com", when, new BigDecimal("5.0"), items);
        assertContract(a, equal, new OrderDTO());
    }

    @Test
    void loginRequest() {
        LoginRequest a = new LoginRequest();
        a.setEmail("e@e.com");
        a.setPassword("pwd");
        LoginRequest equal = new LoginRequest();
        equal.setEmail("e@e.com");
        equal.setPassword("pwd");
        LoginRequest different = new LoginRequest();
        different.setEmail("x");
        different.setPassword("y");
        assertContract(a, equal, different);
    }

    @Test
    void statsDTO_andNestedClasses() {
        // TopBookEntry
        StatsDTO.TopBookEntry book1 = new StatsDTO.TopBookEntry("Clean Code", 10L);
        StatsDTO.TopBookEntry book2 = new StatsDTO.TopBookEntry("Clean Code", 10L);
        assertContract(book1, book2, new StatsDTO.TopBookEntry("Other", 1L));

        // TopClientEntry
        StatsDTO.TopClientEntry client1 = new StatsDTO.TopClientEntry("e@e.com", "Alice", BigDecimal.TEN);
        StatsDTO.TopClientEntry client2 = new StatsDTO.TopClientEntry("e@e.com", "Alice", BigDecimal.TEN);
        assertContract(client1, client2, new StatsDTO.TopClientEntry("x@x.com", "Bob", BigDecimal.ONE));

        // MonthlyEntry
        StatsDTO.MonthlyEntry month1 = new StatsDTO.MonthlyEntry(3, 5L, BigDecimal.valueOf(100));
        StatsDTO.MonthlyEntry month2 = new StatsDTO.MonthlyEntry(3, 5L, BigDecimal.valueOf(100));
        assertContract(month1, month2, new StatsDTO.MonthlyEntry(4, 1L, BigDecimal.ONE));

        // StatsDTO itself
        StatsDTO a = new StatsDTO(1L, 1L, 0L, BigDecimal.TEN, 5L, 3L, List.of(), List.of(), List.of());
        StatsDTO b = new StatsDTO(1L, 1L, 0L, BigDecimal.TEN, 5L, 3L, List.of(), List.of(), List.of());
        assertContract(a, b, new StatsDTO());
        assertNotNull(a.toString());
    }

    @Test
    void dtoSetters_coverAllLombokGeneratedSetters() {
        // BookDTO
        BookDTO book = new BookDTO();
        book.setName("n");
        book.setGenre("g");
        book.setAgeGroup(AgeGroup.ADULT);
        book.setPrice(new BigDecimal("9.99"));
        book.setPublicationDate(LocalDate.of(2020, 1, 1));
        book.setAuthor("auth");
        book.setPages(100);
        book.setCharacteristics("ch");
        book.setDescription("desc");
        book.setLanguage(Language.ENGLISH);
        assertEquals("n", book.getName());
        assertEquals("g", book.getGenre());
        assertEquals(AgeGroup.ADULT, book.getAgeGroup());
        assertEquals(new BigDecimal("9.99"), book.getPrice());
        assertEquals(LocalDate.of(2020, 1, 1), book.getPublicationDate());
        assertEquals("auth", book.getAuthor());
        assertEquals(100, book.getPages());
        assertEquals("ch", book.getCharacteristics());
        assertEquals("desc", book.getDescription());
        assertEquals(Language.ENGLISH, book.getLanguage());

        // BookItemDTO
        BookItemDTO item = new BookItemDTO();
        item.setBookName("book");
        item.setQuantity(2);
        assertEquals("book", item.getBookName());
        assertEquals(2, item.getQuantity());

        // ClientDTO
        ClientDTO client = new ClientDTO();
        client.setEmail("c@c.com");
        client.setPassword("pwd");
        client.setName("Name");
        client.setBalance(BigDecimal.TEN);
        client.setBlocked(true);
        assertEquals("c@c.com", client.getEmail());
        assertEquals("pwd", client.getPassword());
        assertEquals("Name", client.getName());
        assertEquals(BigDecimal.TEN, client.getBalance());
        assertTrue(client.isBlocked());

        // EmployeeDTO
        EmployeeDTO emp = new EmployeeDTO();
        emp.setEmail("e@e.com");
        emp.setPassword("pwd");
        emp.setName("Name");
        emp.setPhone("555");
        emp.setBirthDate(LocalDate.of(1990, 1, 1));
        assertEquals("e@e.com", emp.getEmail());
        assertEquals("pwd", emp.getPassword());
        assertEquals("Name", emp.getName());
        assertEquals("555", emp.getPhone());
        assertEquals(LocalDate.of(1990, 1, 1), emp.getBirthDate());

        // OrderDTO
        LocalDateTime when = LocalDateTime.of(2020, 1, 1, 10, 0);
        List<BookItemDTO> items = List.of(new BookItemDTO("book", 1));
        OrderDTO order = new OrderDTO();
        order.setId(1L);
        order.setClientEmail("c@c.com");
        order.setEmployeeEmail("e@e.com");
        order.setOrderDate(when);
        order.setPrice(new BigDecimal("5.0"));
        order.setBookItems(items);
        assertEquals(1L, order.getId());
        assertEquals("c@c.com", order.getClientEmail());
        assertEquals("e@e.com", order.getEmployeeEmail());
        assertEquals(when, order.getOrderDate());
        assertEquals(new BigDecimal("5.0"), order.getPrice());
        assertEquals(items, order.getBookItems());

        // StatsDTO
        StatsDTO stats = new StatsDTO();
        stats.setTotalOrders(10L);
        stats.setConfirmedOrders(8L);
        stats.setPendingOrders(2L);
        stats.setTotalRevenue(BigDecimal.valueOf(500));
        stats.setTotalBooks(20L);
        stats.setTotalClients(15L);
        stats.setTopBooks(List.of());
        stats.setTopClients(List.of());
        stats.setMonthlySales(List.of());
        assertEquals(10L, stats.getTotalOrders());
        assertEquals(8L, stats.getConfirmedOrders());
        assertEquals(2L, stats.getPendingOrders());
        assertEquals(BigDecimal.valueOf(500), stats.getTotalRevenue());
        assertEquals(20L, stats.getTotalBooks());
        assertEquals(15L, stats.getTotalClients());

        // StatsDTO.TopBookEntry
        StatsDTO.TopBookEntry topBook = new StatsDTO.TopBookEntry();
        topBook.setBookName("Clean Code");
        topBook.setQuantitySold(7L);
        assertEquals("Clean Code", topBook.getBookName());
        assertEquals(7L, topBook.getQuantitySold());

        // StatsDTO.TopClientEntry
        StatsDTO.TopClientEntry topClient = new StatsDTO.TopClientEntry();
        topClient.setEmail("a@a.com");
        topClient.setName("Alice");
        topClient.setTotalSpent(BigDecimal.valueOf(200));
        assertEquals("a@a.com", topClient.getEmail());
        assertEquals("Alice", topClient.getName());
        assertEquals(BigDecimal.valueOf(200), topClient.getTotalSpent());

        // StatsDTO.MonthlyEntry
        StatsDTO.MonthlyEntry monthly = new StatsDTO.MonthlyEntry();
        monthly.setMonth(6);
        monthly.setOrdersCount(4L);
        monthly.setRevenue(BigDecimal.valueOf(120));
        assertEquals(6, monthly.getMonth());
        assertEquals(4L, monthly.getOrdersCount());
        assertEquals(BigDecimal.valueOf(120), monthly.getRevenue());
    }

    @Test
    void registerRequest() {
        RegisterRequest a = new RegisterRequest();
        a.setName("name");
        a.setEmail("e@e.com");
        a.setPassword("pwd");
        a.setConfirmPassword("pwd");
        RegisterRequest equal = new RegisterRequest();
        equal.setName("name");
        equal.setEmail("e@e.com");
        equal.setPassword("pwd");
        equal.setConfirmPassword("pwd");
        RegisterRequest different = new RegisterRequest();
        different.setName("x");
        assertContract(a, equal, different);
    }
}
