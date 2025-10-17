package com.test.library.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.test.library.model.Author;
import com.test.library.repository.AuthorRepository;

import jakarta.transaction.Transactional;

@Service
public class AuthorService {

    private final AuthorRepository repository;

    public AuthorService(AuthorRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public List<Author> getAll() {
        List<Author> result = repository.findAll();
        return result;
    }

    @Transactional
    public Author getById(Long id) {
        Author entity = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Author not found"));

        return entity;
    }

    @Transactional
    public Author create(Author entity) {
        repository.findByName(entity.getName()).ifPresent(value -> {
            throw new IllegalArgumentException("Name already used");
        });
        entity = repository.save(entity);
        return entity;
    }

    @Transactional
    public Author update(Author entity, Long id) {
        Author oldEntity = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Author not found"));

        repository.findByName(entity.getName()).ifPresent(value -> {
            if (!value.getId().equals(id)) {
                throw new IllegalArgumentException("Name already used");
            }
        });

        entity.setId(oldEntity.getId());

        entity = repository.save(entity);
        return entity;
    }

    @Transactional
    public void delete(Long id) {
        Author entity = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Author not found"));
        repository.delete(entity);
    }

}
