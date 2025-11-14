package com.example.practice_2.service.impl;

import com.example.practice_2.model.Person;
import com.example.practice_2.repository.PersonRepository;
import com.example.practice_2.service.PersonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PersonServiceImpl implements PersonService {

    @Autowired
    private PersonRepository personRepository;

    @Override
    public List<Person> findAll() {
        return personRepository.findAll();
    }

    @Override
    public Page<Person> findAll(Pageable pageable) {
        return personRepository.findAll(pageable);
    }

    @Override
    public List<Person> findAllActive() {
        return personRepository.findAllActive();
    }

    @Override
    public Optional<Person> findById(Long id) {
        return personRepository.findById(id);
    }

    @Override
    public Person save(Person person) {
        return personRepository.save(person);
    }

    @Override
    public Person update(Long id, Person person) {
        Optional<Person> existingPerson = personRepository.findById(id);
        if (existingPerson.isPresent()) {
            if (existingPerson.get().getDeleted()) {
                throw new RuntimeException("Cannot update a deleted person with id: " + id);
            }
            person.setId(id);
            return personRepository.save(person);
        } else {
            throw new RuntimeException("Person not found with id: " + id);
        }
    }

    @Override
    public void deleteById(Long id) {
        personRepository.deleteById(id);
    }

    @Override
    public void softDeleteById(Long id) {
        personRepository.softDeleteById(id);
    }

    @Override
    public void multipleHardDelete(List<Long> ids) {
        personRepository.deleteAllByIdInBatch(ids);
    }

    @Override
    public void multipleSoftDelete(List<Long> ids) {
        for (Long id : ids) {
            personRepository.softDeleteById(id);
        }
    }

    @Override
    public List<Person> findByNameContaining(String name) {
        List<Person> persons = personRepository.findByNameContainingIgnoreCase(name);
        return persons.stream()
                .filter(p -> !p.getDeleted())
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public Optional<Person> findByEmail(String email) {
        Person person = personRepository.findByEmailAndNotDeleted(email);
        if (person != null) {
            return Optional.of(person);
        }
        return Optional.empty();
    }
}