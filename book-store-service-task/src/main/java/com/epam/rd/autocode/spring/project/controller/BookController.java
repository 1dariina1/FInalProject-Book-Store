package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;

    @GetMapping()
    public ResponseEntity<Page<BookDTO>> getAllBooks(
            @RequestParam(defaultValue = "") String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String dir) {
        return ResponseEntity.ok(bookService.getBooks(query, page, size, sort, dir));
    }

    @GetMapping("/{name}")
    public ResponseEntity<BookDTO> getBookByName(@PathVariable String name) {
        return ResponseEntity.ok(bookService.getBookByName(name));
    }

    @PutMapping("/{name}")
    public ResponseEntity<BookDTO> updateBookByName(@PathVariable String name, @RequestBody @Valid BookDTO book) {
        return ResponseEntity.ok(bookService.updateBookByName(name, book));
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<Void> deleteBookByName(
            @PathVariable String name,
            @RequestParam(defaultValue = "false") boolean force) {
        bookService.deleteBookByName(name, force);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<BookDTO> addBook(@RequestBody @Valid BookDTO book){
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.addBook(book));
    }
}
