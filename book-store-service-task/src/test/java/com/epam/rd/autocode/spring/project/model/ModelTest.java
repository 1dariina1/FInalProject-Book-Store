package com.epam.rd.autocode.spring.project.model;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Exercises every getter/setter, constructor, builder, equals/hashCode and
 * toString of the model classes so that method and line coverage reach 100%.
 */
class ModelTest {

    @Test
    void user_gettersSettersBuilderEqualsHashCodeToString() {
        User u = new User();
        u.setId(1L);
        u.setEmail("a@a.com");
        u.setPassword("pwd");
        u.setName("Name");
        u.setRole(Role.CUSTOMER);

        assertEquals(1L, u.getId());
        assertEquals("a@a.com", u.getEmail());
        assertEquals("pwd", u.getPassword());
        assertEquals("Name", u.getName());
        assertEquals(Role.CUSTOMER, u.getRole());

        User allArgs = new User(1L, "a@a.com", "pwd", "Name", Role.CUSTOMER);
        User built = User.builder()
                .id(1L)
                .email("a@a.com")
                .password("pwd")
                .name("Name")
                .role(Role.CUSTOMER)
                .build();

        assertEquals(u, allArgs);
        assertEquals(u, built);
        assertEquals(u.hashCode(), allArgs.hashCode());
        assertNotNull(u.toString());
        assertNotNull(User.builder().toString());

        assertEquals(u, u);
        assertNotEquals(u, null);
        assertNotEquals(u, "string");
        assertNotEquals(u, new User(2L, "b@b.com", "x", "Other", Role.ADMIN));
    }

    @Test
    void employee_gettersSettersBuilderEqualsHashCodeToString() {
        Employee e = new Employee();
        e.setId(1L);
        e.setEmail("emp@a.com");
        e.setPassword("pwd");
        e.setName("Emp");
        e.setRole(Role.EMPLOYEE);
        e.setPhone("555");
        e.setBirthDate(LocalDate.of(1990, 1, 1));

        assertEquals("555", e.getPhone());
        assertEquals(LocalDate.of(1990, 1, 1), e.getBirthDate());
        assertEquals("emp@a.com", e.getEmail());

        Employee ctor = new Employee(1L, "emp@a.com", "pwd", "Emp", "555",
                LocalDate.of(1990, 1, 1), Role.EMPLOYEE);
        Employee built = Employee.builder()
                .id(1L)
                .email("emp@a.com")
                .password("pwd")
                .name("Emp")
                .role(Role.EMPLOYEE)
                .phone("555")
                .birthDate(LocalDate.of(1990, 1, 1))
                .build();

        assertEquals(e, ctor);
        assertEquals(e, built);
        assertEquals(e.hashCode(), ctor.hashCode());
        assertNotNull(e.toString());
        assertNotNull(Employee.builder().toString());

        assertEquals(e, e);
        assertNotEquals(e, null);
        assertNotEquals(e, "string");
        assertNotEquals(e, new Employee(2L, "x@x.com", "x", "X", "1",
                LocalDate.of(2000, 1, 1), Role.ADMIN));
    }

    @Test
    void client_gettersSettersEqualsHashCodeToString() {
        Client c = new Client();
        c.setId(1L);
        c.setEmail("cli@a.com");
        c.setPassword("pwd");
        c.setName("Cli");
        c.setRole(Role.CUSTOMER);
        c.setBalance(new BigDecimal("100.00"));
        c.setBlocked(true);

        assertEquals(new BigDecimal("100.00"), c.getBalance());
        assertTrue(c.isBlocked());

        Client ctor = new Client(1L, "cli@a.com", "pwd", "Cli",
                new BigDecimal("100.00"), Role.CUSTOMER);
        ctor.setBlocked(true);

        assertEquals(c, ctor);
        assertEquals(c.hashCode(), ctor.hashCode());
        assertNotNull(c.toString());

        assertEquals(c, c);
        assertNotEquals(c, null);
        assertNotEquals(c, "string");
        assertNotEquals(c, new Client(2L, "x@x.com", "x", "X",
                BigDecimal.ZERO, Role.ADMIN));
    }

    @Test
    void book_gettersSettersAllArgsEqualsHashCodeToString() {
        Book b = new Book();
        b.setId(1L);
        b.setName("Title");
        b.setGenre("Genre");
        b.setAgeGroup(AgeGroup.ADULT);
        b.setPrice(new BigDecimal("9.99"));
        b.setPublicationDate(LocalDate.of(2020, 1, 1));
        b.setAuthor("Author");
        b.setPages(100);
        b.setCharacteristics("chars");
        b.setDescription("desc");
        b.setLanguage(Language.ENGLISH);

        assertEquals(1L, b.getId());
        assertEquals("Title", b.getName());
        assertEquals("Genre", b.getGenre());
        assertEquals(AgeGroup.ADULT, b.getAgeGroup());
        assertEquals(new BigDecimal("9.99"), b.getPrice());
        assertEquals(LocalDate.of(2020, 1, 1), b.getPublicationDate());
        assertEquals("Author", b.getAuthor());
        assertEquals(100, b.getPages());
        assertEquals("chars", b.getCharacteristics());
        assertEquals("desc", b.getDescription());
        assertEquals(Language.ENGLISH, b.getLanguage());

        Book allArgs = new Book(1L, "Title", "Genre", AgeGroup.ADULT,
                new BigDecimal("9.99"), LocalDate.of(2020, 1, 1), "Author",
                100, "chars", "desc", Language.ENGLISH);

        assertEquals(b, allArgs);
        assertEquals(b.hashCode(), allArgs.hashCode());
        assertNotNull(b.toString());

        assertEquals(b, b);
        assertNotEquals(b, null);
        assertNotEquals(b, "string");
        assertNotEquals(b, new Book());
    }

    @Test
    void bookItem_gettersSettersAllArgsEqualsHashCodeToString() {
        Book book = new Book();
        book.setId(5L);
        Order order = new Order();
        order.setId(7L);

        BookItem item = new BookItem();
        item.setId(1L);
        item.setBook(book);
        item.setOrder(order);
        item.setQuantity(3);

        assertEquals(1L, item.getId());
        assertEquals(book, item.getBook());
        assertEquals(order, item.getOrder());
        assertEquals(3, item.getQuantity());

        BookItem allArgs = new BookItem(1L, order, book, 3);

        assertEquals(item, allArgs);
        assertEquals(item.hashCode(), allArgs.hashCode());
        assertNotNull(item.toString());

        assertEquals(item, item);
        assertNotEquals(item, null);
        assertNotEquals(item, "string");
        assertNotEquals(item, new BookItem());
    }

    @Test
    void order_gettersSettersAllArgsEqualsHashCodeToString() {
        Client client = new Client();
        client.setId(2L);
        Employee employee = new Employee();
        employee.setId(3L);
        BookItem item = new BookItem();
        item.setId(4L);
        List<BookItem> items = List.of(item);
        LocalDateTime when = LocalDateTime.of(2020, 1, 1, 10, 0);

        Order order = new Order();
        order.setId(1L);
        order.setClient(client);
        order.setEmployee(employee);
        order.setOrderDate(when);
        order.setPrice(new BigDecimal("50.00"));
        order.setBookItems(items);

        assertEquals(1L, order.getId());
        assertEquals(client, order.getClient());
        assertEquals(employee, order.getEmployee());
        assertEquals(when, order.getOrderDate());
        assertEquals(new BigDecimal("50.00"), order.getPrice());
        assertEquals(items, order.getBookItems());

        Order allArgs = new Order(1L, client, employee, when,
                new BigDecimal("50.00"), items);

        assertEquals(order, allArgs);
        assertEquals(order.hashCode(), allArgs.hashCode());
        assertNotNull(order.toString());

        assertEquals(order, order);
        assertNotEquals(order, null);
        assertNotEquals(order, "string");
        assertNotEquals(order, new Order());
    }
}
