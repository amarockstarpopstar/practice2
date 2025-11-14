package com.example.practice_2.service;

import com.example.practice_2.model.Person;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface PersonService {
    List<Person> findAll();
    Page<Person> findAll(Pageable pageable);
    List<Person> findAllActive();
    Optional<Person> findById(Long id);
    Person save(Person person);
    Person update(Long id, Person person);
    void deleteById(Long id);  // Hard delete
    void softDeleteById(Long id);  // Soft delete
    void multipleHardDelete(List<Long> ids);
    void multipleSoftDelete(List<Long> ids);
    List<Person> findByNameContaining(String name);
    Optional<Person> findByEmail(String email);
}