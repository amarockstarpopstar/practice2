package com.example.practice_2.controller;

import com.example.practice_2.model.Person;
import com.example.practice_2.service.PersonService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/persons")
public class PersonController {

    @Autowired
    private PersonService personService;

    @GetMapping
    public String listPersons(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String name,
            Model model) {

        Pageable pageable = PageRequest.of(page, size);
        List<Person> allPersons;

        if (name != null && !name.isEmpty()) {
            allPersons = personService.findByNameContaining(name);
        } else {
            allPersons = personService.findAll(); // Show all persons including deleted ones
        }

        // Paginate the results manually
        int start = page * size;
        int end = Math.min(start + size, allPersons.size());
        List<Person> pageContent = start < allPersons.size() ? allPersons.subList(start, end) : List.of();

        int totalPages = (int) Math.ceil((double) allPersons.size() / size);

        model.addAttribute("persons", pageContent);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalItems", allPersons.size());

        // Add pagination data
        if (totalPages > 0) {
            List<Integer> pageNumbers = IntStream.rangeClosed(1, totalPages)
                    .boxed()
                    .collect(Collectors.toList());
            model.addAttribute("pageNumbers", pageNumbers);
        }

        model.addAttribute("name", name);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("size", size);

        return "persons/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("person", new Person());
        return "persons/form";
    }

    @PostMapping
    public String createPerson(@Valid @ModelAttribute("person") Person person, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "persons/form";
        }

        // Check if email already exists (excluding soft-deleted records)
        Optional<Person> existingPerson = personService.findByEmail(person.getEmail());
        if (existingPerson.isPresent() && !existingPerson.get().getDeleted()) {
            model.addAttribute("error", "Email already exists");
            return "persons/form";
        }

        personService.save(person);
        return "redirect:/persons";
    }

    @GetMapping("/{id}/edit")
    public String showUpdateForm(@PathVariable("id") Long id, Model model) {
        Person person = personService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid person Id:" + id));
        
        model.addAttribute("person", person);
        return "persons/form";
    }

    @PutMapping("/{id}")
    public String updatePerson(@PathVariable("id") Long id, @Valid @ModelAttribute("person") Person person,
                              BindingResult result, Model model) {
        if (result.hasErrors()) {
            person.setId(id);
            return "persons/form";
        }

        Person existingPerson = personService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid person Id:" + id));

        // Check if email already exists for a different person (excluding soft-deleted records)
        if (!existingPerson.getEmail().equals(person.getEmail())) {
            Optional<Person> emailCheck = personService.findByEmail(person.getEmail());
            if (emailCheck.isPresent() && !emailCheck.get().getDeleted() && !emailCheck.get().getId().equals(id)) {
                model.addAttribute("error", "Email already exists");
                return "persons/form";
            }
        }

        personService.update(id, person);
        return "redirect:/persons";
    }

    @PostMapping("/{id}/hard-delete")
    public String deletePerson(@PathVariable("id") Long id) {
        personService.deleteById(id); // Hard delete
        return "redirect:/persons";
    }
    
    @PostMapping("/{id}/soft-delete")
    public String softDeletePerson(@PathVariable("id") Long id) {
        personService.softDeleteById(id);
        return "redirect:/persons";
    }
    
    @PostMapping("/delete-multiple")
    public String multipleDelete(@RequestParam("ids") List<Long> ids, @RequestParam("deleteType") String deleteType) {
        if (ids != null && !ids.isEmpty()) {
            if ("hard".equals(deleteType)) {
                personService.multipleHardDelete(ids);
            } else if ("soft".equals(deleteType)) {
                personService.multipleSoftDelete(ids);
            }
        }
        return "redirect:/persons";
    }
}