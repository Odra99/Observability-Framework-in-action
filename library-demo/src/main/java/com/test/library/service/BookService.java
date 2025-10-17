package com.test.library.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.test.library.model.Book;
import com.test.library.repository.BookRepository;

import jakarta.transaction.Transactional;

@Service
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> getAll() {
        List<Book> result = repository.findAll();
        return result;
    }

    public Book getById(Long id) {
        Book entity = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Book not found"));

        return entity;
    }

    @Transactional
    public Book create(Book entity) {
        repository.findByTitle(entity.getTitle()).ifPresent(value -> {
            throw new IllegalArgumentException("Title already used");
        });
        entity = repository.save(entity);
        return entity;
    }

    @Transactional
    public Book update(Book entity, Long id) {
        Book oldEntity = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Book not found"));

        repository.findByTitle(entity.getTitle()).ifPresent(value -> {
            if (!value.getId().equals(id)) {
                throw new IllegalArgumentException("Title already used");
            }
        });

        entity.setId(oldEntity.getId());

        entity = repository.save(entity);
        return entity;
    }

    @Transactional
    public void delete(Long id) {
        Book entity = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Book not found"));
        repository.delete(entity);
    }

}
