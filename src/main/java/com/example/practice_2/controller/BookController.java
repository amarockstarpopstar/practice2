package com.example.practice_2.controller;

import com.example.practice_2.model.Book;
import com.example.practice_2.service.BookService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/books")
public class BookController {

    @Autowired
    private BookService bookService;

    @GetMapping
    public String listBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String minPrice,
            @RequestParam(required = false) String maxPrice,
            Model model) {

        // Convert string parameters to BigDecimal
        BigDecimal minPriceDecimal = null;
        BigDecimal maxPriceDecimal = null;

        if (minPrice != null && !minPrice.isEmpty()) {
            try {
                minPriceDecimal = new BigDecimal(minPrice);
            } catch (NumberFormatException e) {
                // Handle invalid number format
                minPriceDecimal = null;
            }
        }

        if (maxPrice != null && !maxPrice.isEmpty()) {
            try {
                maxPriceDecimal = new BigDecimal(maxPrice);
            } catch (NumberFormatException e) {
                // Handle invalid number format
                maxPriceDecimal = null;
            }
        }

        // Apply filtering and sorting through service method
        List<Book> books = bookService.filterAndSort(title, author, year, minPriceDecimal, maxPriceDecimal, sortBy, sortDir);

        // For book listing, show all books (including deleted ones)
        if (title == null || title.isEmpty()) {
            books = bookService.findAll(); // Show all books
        } else {
            // For search, show only non-deleted books
            books = bookService.findByNameContaining(title).stream()
                .filter(b -> !b.getDeleted())
                .collect(java.util.stream.Collectors.toList());
        }

        // Paginate the filtered results
        int start = page * size;
        int end = Math.min(start + size, books.size());
        List<Book> pageContent = start < books.size() ? books.subList(start, end) : List.of();

        int totalPages = (int) Math.ceil((double) books.size() / size);

        model.addAttribute("books", pageContent);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", books.size());

        // Add pagination data
        if (totalPages > 0) {
            List<Integer> pageNumbers = IntStream.rangeClosed(1, totalPages)
                    .boxed()
                    .collect(Collectors.toList());
            model.addAttribute("pageNumbers", pageNumbers);
        }

        model.addAttribute("title", title);
        model.addAttribute("author", author);
        model.addAttribute("year", year);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("size", size);

        return "books/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("book", new Book());
        return "books/form";
    }

    @PostMapping
    public String createBook(@Valid @ModelAttribute("book") Book book, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "books/form";
        }
        
        bookService.save(book);
        return "redirect:/books";
    }

    @GetMapping("/{id}/edit")
    public String showUpdateForm(@PathVariable("id") Long id, Model model) {
        Book book = bookService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid book Id:" + id));
        
        model.addAttribute("book", book);
        return "books/form";
    }

    @PutMapping("/{id}")
    public String updateBook(@PathVariable("id") Long id, @Valid @ModelAttribute("book") Book book, 
                            BindingResult result, Model model) {
        if (result.hasErrors()) {
            book.setId(id);
            return "books/form";
        }
        
        bookService.update(id, book);
        return "redirect:/books";
    }

    @PostMapping("/{id}/delete")
    public String deleteBook(@PathVariable("id") Long id) {
        bookService.deleteById(id);
        return "redirect:/books";
    }
}