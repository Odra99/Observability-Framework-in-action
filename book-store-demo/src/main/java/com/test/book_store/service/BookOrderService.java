package com.test.book_store.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.test.book_store.model.Book;
import com.test.book_store.model.BookOrder;
import com.test.book_store.repository.BookOrderRepository;

import jakarta.transaction.Transactional;

@Service
public class BookOrderService {

    private final BookOrderRepository repository;
    private final BookService bookService;

    public BookOrderService(BookOrderRepository repository, BookService bookService) {
        this.repository = repository;
        this.bookService = bookService;
    }

    @Transactional
    public BookOrder create(BookOrder entity) {
        Book book = bookService.getBookById(entity.getBook().getId());
        entity.setBook(book);
        entity = repository.save(entity);
        return entity;
    }

    public BookOrder getById(Long id) {
        return repository.findById(id) .orElseThrow(() -> new NoSuchElementException("Book Order not found"));

    }

    public List<BookOrder> getAll() {
        List<BookOrder> result = repository.findAll();
        return result;
    }
    
}
