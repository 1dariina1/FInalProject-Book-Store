package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.BookItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookItemRepository extends JpaRepository<BookItem, Long> {
    List<BookItem> findByBook(Book book);

    @Query("SELECT bi.book.name, SUM(bi.quantity) " +
           "FROM BookItem bi " +
           "GROUP BY bi.book.name " +
           "ORDER BY SUM(bi.quantity) DESC")
    List<Object[]> getTopBooksByQuantity();
}
