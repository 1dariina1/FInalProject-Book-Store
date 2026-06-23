package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.BookHasDependenciesException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.security.CustomUserDetailsService;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(value = BookController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BookService bookService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private BookDTO bookDTO;

    @BeforeEach
    void setUp() {
        bookDTO = new BookDTO("Test Book", "Fiction", AgeGroup.ADULT,
                BigDecimal.valueOf(19.99), LocalDate.of(2020, 1, 1),
                "Test Author", 300, "chars", "desc", Language.ENGLISH);
    }

    @Test
    void getAllBooks_returnsPage() throws Exception {
        when(bookService.getBooks("", 0, 8, "name", "asc"))
                .thenReturn(new PageImpl<>(List.of(bookDTO), PageRequest.of(0, 8), 1));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Test Book"));
    }

    @Test
    void getBookByName_found_returnsBook() throws Exception {
        when(bookService.getBookByName("Test Book")).thenReturn(bookDTO);

        mockMvc.perform(get("/api/books/Test Book"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Book"));
    }

    @Test
    void addBook_validBook_returnsCreated() throws Exception {
        when(bookService.addBook(any(BookDTO.class))).thenReturn(bookDTO);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Test Book"));
    }

    @Test
    void updateBook_returnsUpdatedBook() throws Exception {
        when(bookService.updateBookByName(eq("Test Book"), any(BookDTO.class))).thenReturn(bookDTO);

        mockMvc.perform(put("/api/books/Test Book")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Test Book"));
    }

    @Test
    void deleteBook_returnsNoContent() throws Exception {
        doNothing().when(bookService).deleteBookByName("Test Book", false);

        mockMvc.perform(delete("/api/books/Test Book"))
                .andExpect(status().isNoContent());

        verify(bookService).deleteBookByName("Test Book", false);
    }

    @Test
    void getBookByName_notFound_returns404() throws Exception {
        when(bookService.getBookByName("Unknown")).thenThrow(new NotFoundException("Book not found"));

        mockMvc.perform(get("/api/books/Unknown"))
                .andExpect(status().isNotFound());
    }

    @Test
    void addBook_invalidBook_returnsBadRequest() throws Exception {
        BookDTO invalid = new BookDTO();

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addBook_duplicate_returnsConflict() throws Exception {
        when(bookService.addBook(any(BookDTO.class)))
                .thenThrow(new AlreadyExistException("Book is already exist"));

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookDTO)))
                .andExpect(status().isConflict());
    }

    @Test
    void updateBook_notFound_returns404() throws Exception {
        when(bookService.updateBookByName(eq("Unknown"), any(BookDTO.class)))
                .thenThrow(new NotFoundException("Book not found"));

        mockMvc.perform(put("/api/books/Unknown")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookDTO)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteBook_withDependencies_returnsConflict() throws Exception {
        doThrow(new BookHasDependenciesException("Book has dependencies",
                List.of(Map.of("orderId", 1L, "clientEmail", "c@test.com", "orderDate", "2024-01-01"))))
                .when(bookService).deleteBookByName("Test Book", false);

        mockMvc.perform(delete("/api/books/Test Book"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.dependencies").isArray());
    }
}
