package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.BookHasDependenciesException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.repo.BookItemRepository;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.impl.BookServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookItemRepository bookItemRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book book;
    private BookDTO bookDTO;

    @BeforeEach
    void setUp() {
        book = new Book(1L, "Test Book", "Fiction", AgeGroup.ADULT,
                BigDecimal.valueOf(19.99), LocalDate.of(2020, 1, 1),
                "Test Author", 300, "chars", "desc", Language.ENGLISH);

        bookDTO = new BookDTO("Test Book", "Fiction", AgeGroup.ADULT,
                BigDecimal.valueOf(19.99), LocalDate.of(2020, 1, 1),
                "Test Author", 300, "chars", "desc", Language.ENGLISH);
    }

    @Test
    void getBookByName_found_returnsDTO() {
        when(bookRepository.getBooksByName("Test Book")).thenReturn(Optional.of(book));
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        BookDTO result = bookService.getBookByName("Test Book");

        assertNotNull(result);
        assertEquals("Test Book", result.getName());
    }

    @Test
    void getBookByName_notFound_throwsNotFoundException() {
        when(bookRepository.getBooksByName("Unknown")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> bookService.getBookByName("Unknown"));
    }

    @Test
    void addBook_newBook_returnsSavedDTO() {
        when(bookRepository.getBooksByName(bookDTO.getName())).thenReturn(Optional.empty());
        when(modelMapper.map(bookDTO, Book.class)).thenReturn(book);
        when(bookRepository.save(book)).thenReturn(book);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        BookDTO result = bookService.addBook(bookDTO);

        assertNotNull(result);
        verify(bookRepository).save(book);
    }

    @Test
    void addBook_existingBook_throwsAlreadyExistException() {
        when(bookRepository.getBooksByName(bookDTO.getName())).thenReturn(Optional.of(book));

        assertThrows(AlreadyExistException.class, () -> bookService.addBook(bookDTO));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateBookByName_found_returnsUpdatedDTO() {
        when(bookRepository.getBooksByName("Test Book")).thenReturn(Optional.of(book));
        when(bookRepository.save(book)).thenReturn(book);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        BookDTO result = bookService.updateBookByName("Test Book", bookDTO);

        assertNotNull(result);
        verify(bookRepository).save(book);
    }

    @Test
    void updateBookByName_notFound_throwsNotFoundException() {
        when(bookRepository.getBooksByName("Unknown")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> bookService.updateBookByName("Unknown", bookDTO));
    }

    @Test
    void deleteBookByName_callsRepository() {
        when(bookRepository.getBooksByName("Test Book")).thenReturn(Optional.of(book));
        when(bookItemRepository.findByBook(book)).thenReturn(List.of());

        bookService.deleteBookByName("Test Book", false);

        verify(bookRepository).delete(book);
    }

    @Test
    void getBooks_returnsPage() {
        Pageable pageable = PageRequest.of(0, 8, Sort.by(Sort.Direction.ASC, "name"));
        Page<Book> bookPage = new PageImpl<>(List.of(book), pageable, 1);

        when(bookRepository.findByNameContainingIgnoreCase("test", pageable)).thenReturn(bookPage);
        when(modelMapper.map(book, BookDTO.class)).thenReturn(bookDTO);

        Page<BookDTO> result = bookService.getBooks("test", 0, 8, "name", "asc");

        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
    }

    @Test
    void deleteBookByName_notFound_throwsNotFoundException() {
        when(bookRepository.getBooksByName("Unknown")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> bookService.deleteBookByName("Unknown", false));
        verify(bookRepository, never()).delete(any());
    }

    @Test
    void deleteBookByName_withDependencies_throwsBookHasDependenciesException() {
        Order order = mock(Order.class);
        Client client = mock(Client.class);
        BookItem bookItem = mock(BookItem.class);

        when(bookRepository.getBooksByName("Test Book")).thenReturn(Optional.of(book));
        when(bookItemRepository.findByBook(book)).thenReturn(List.of(bookItem));
        when(bookItem.getOrder()).thenReturn(order);
        when(order.getId()).thenReturn(1L);
        when(order.getClient()).thenReturn(client);
        when(client.getEmail()).thenReturn("client@test.com");
        when(order.getOrderDate()).thenReturn(LocalDateTime.of(2024, 1, 1, 0, 0));

        assertThrows(BookHasDependenciesException.class,
                () -> bookService.deleteBookByName("Test Book", false));
        verify(bookRepository, never()).delete(any());
    }

    @Test
    void deleteBookByName_force_deletesItemsThenBook() {
        BookItem bookItem = mock(BookItem.class);

        when(bookRepository.getBooksByName("Test Book")).thenReturn(Optional.of(book));
        when(bookItemRepository.findByBook(book)).thenReturn(List.of(bookItem));

        bookService.deleteBookByName("Test Book", true);

        verify(bookItemRepository).deleteAll(List.of(bookItem));
        verify(bookRepository).delete(book);
    }
}
