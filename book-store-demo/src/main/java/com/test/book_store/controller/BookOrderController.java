package com.test.book_store.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.test.book_store.model.BookOrder;
import com.test.book_store.service.BookOrderService;

@RestController
@RequestMapping(value = "/book_orders")
public class BookOrderController {

    private final BookOrderService service;
    Logger logger = LoggerFactory.getLogger(BookOrderController.class);

    public BookOrderController(BookOrderService service) {
        this.service = service;
    }

    @GetMapping
    public List<BookOrder> getAll() {
        List<BookOrder> result = service.getAll();
        return result;
    }

    @GetMapping("/{id}")
    public BookOrder getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public BookOrder create(@RequestBody BookOrder entity) {
        return service.create(entity);
    }

}
