package com.example.practice_2.repository;

import com.example.practice_2.model.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {
    
    // Find active (not deleted) persons
    @Query("SELECT p FROM Person p WHERE p.deleted = false")
    List<Person> findAllActive();
    
    // Soft delete by setting deleted flag
    @Modifying
    @Transactional
    @Query("UPDATE Person p SET p.deleted = true WHERE p.id = :id")
    void softDeleteById(@Param("id") Long id);
    
    // Find by name
    List<Person> findByNameContainingIgnoreCase(String name);
    
    // Find non-deleted person by email
    @Query("SELECT p FROM Person p WHERE p.email = :email AND p.deleted = false")
    Person findByEmailAndNotDeleted(String email);

    // Find any person by email (including deleted)
    Person findByEmail(String email);
}