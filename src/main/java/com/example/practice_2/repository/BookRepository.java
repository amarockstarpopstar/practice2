package com.example.practice_2.repository;

import com.example.practice_2.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long>, JpaSpecificationExecutor<Book> {
    
    // Find by title
    List<Book> findByTitleContainingIgnoreCase(String title);
    
    // Find by author
    List<Book> findByAuthorContainingIgnoreCase(String author);
    
    // Find by publication year
    List<Book> findByPublicationYear(Integer publicationYear);
    
    // Find by price range
    List<Book> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

    // Find all active books (not deleted)
    @Query("SELECT b FROM Book b WHERE b.deleted = false")
    List<Book> findAllActive();

    // Soft delete by setting deleted flag
    @Modifying
    @Transactional
    @Query("UPDATE Book b SET b.deleted = true WHERE b.id = :id")
    void softDeleteById(@Param("id") Long id);
}