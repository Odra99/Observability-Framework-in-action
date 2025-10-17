package com.test.library.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.test.library.model.Author;
import com.test.library.service.AuthorService;

@RestController
@RequestMapping(value = "/authors")
public class AuthorController {

    private final AuthorService service;
    Logger logger = LoggerFactory.getLogger(BookController.class);

    public AuthorController(AuthorService service) {
        this.service = service;
    }

    @GetMapping
    public List<Author> getAll() {
        List<Author> result = service.getAll();
        return result;
    }

    @GetMapping("/{id}")
    public Author getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public Author create(@RequestBody Author entity) {
        return service.create(entity);
    }

    @PutMapping("/{id}")
    public Author update(@RequestBody Author entity, @PathVariable Long id) {

        return service.update(entity, id);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }

}
