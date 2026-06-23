package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.BookHasDependenciesException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.repo.BookItemRepository;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookItemRepository bookItemRepository;
    private final ModelMapper modelMapper;

    @Override
    public BookDTO getBookByName(String name) {
        Book book = bookRepository.getBooksByName(name)
                .orElseThrow(() -> new NotFoundException("Book not found"));
        return modelMapper.map(book, BookDTO.class);
    }

    @Override
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public BookDTO updateBookByName(String name, BookDTO book) {
        Book bookExisting = bookRepository.getBooksByName(name)
                .orElseThrow(() -> new NotFoundException("Book not found"));

        bookExisting.setName(book.getName());
        bookExisting.setAuthor(book.getAuthor());
        bookExisting.setGenre(book.getGenre());
        bookExisting.setDescription(book.getDescription());
        bookExisting.setCharacteristics(book.getCharacteristics());
        bookExisting.setLanguage(book.getLanguage());
        bookExisting.setAgeGroup(book.getAgeGroup());
        bookExisting.setPrice(book.getPrice());
        bookExisting.setPublicationDate(book.getPublicationDate());

        Book saved = bookRepository.save(bookExisting);
        return modelMapper.map(saved, BookDTO.class);
    }

    @Override
    @Transactional
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public void deleteBookByName(String name, boolean force) {
        Book book = bookRepository.getBooksByName(name)
                .orElseThrow(() -> new NotFoundException("Book not found: " + name));

        List<BookItem> bookItems = bookItemRepository.findByBook(book);

        if (!bookItems.isEmpty() && !force) {
            List<Map<String, Object>> dependencies = bookItems.stream()
                    .collect(Collectors.groupingBy(item -> item.getOrder().getId()))
                    .values().stream()
                    .map(items -> {
                        var order = items.get(0).getOrder();
                        Map<String, Object> dep = new LinkedHashMap<>();
                        dep.put("orderId", order.getId());
                        dep.put("clientEmail", order.getClient().getEmail());
                        dep.put("orderDate", order.getOrderDate().toString());
                        return dep;
                    })
                    .collect(Collectors.toList());
            throw new BookHasDependenciesException("Book is referenced in existing orders", dependencies);
        }

        if (!bookItems.isEmpty()) {
            bookItemRepository.deleteAll(bookItems);
        }

        bookRepository.delete(book);
    }

    @Override
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public BookDTO addBook(BookDTO book) {
        if (bookRepository.getBooksByName(book.getName()).isPresent()) {
            throw new AlreadyExistException("Book is already exist");
        }
        Book newBook = modelMapper.map(book, Book.class);
        Book saved = bookRepository.save(newBook);
        return modelMapper.map(saved, BookDTO.class);
    }

    @Override
    public Page<BookDTO> getBooks(String query, int page, int size, String sort, String dir) {
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort));
        Page<Book> books = bookRepository.findByNameContainingIgnoreCase(query, pageable);
        return books.map(b -> modelMapper.map(b, BookDTO.class));
    }
}
