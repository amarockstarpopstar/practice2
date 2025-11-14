package com.example.practice_2.service;

import com.example.practice_2.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BookService {
    List<Book> findAll();
    Page<Book> findAll(Pageable pageable);
    Optional<Book> findById(Long id);
    Book save(Book book);
    Book update(Long id, Book book);
    void deleteById(Long id);
    void softDeleteById(Long id);
    List<Book> findAllActive();
    List<Book> findByNameContaining(String title);
    List<Book> findByAuthor(String author);
    List<Book> findByPublicationYear(Integer year);
    List<Book> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);
    List<Book> filterAndSort(String title, String author, Integer year, BigDecimal minPrice, BigDecimal maxPrice, String sortBy, String direction);
}