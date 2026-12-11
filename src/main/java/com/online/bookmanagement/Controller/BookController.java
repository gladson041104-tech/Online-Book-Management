package com.online.bookmanagement.Controller;


import org.springframework.web.bind.annotation.*;

import com.online.bookmanagement.DTO.BookDTO;
import com.online.bookmanagement.Service.BookService;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    public List<BookDTO> getAllBooks() {
        return service.getAllBooks();
    }

    @GetMapping("/{id}")
    public BookDTO getAllBooks(@PathVariable Long id) {
        return service.getBookById(id);
    }



    @PostMapping
    public BookDTO addBook(@RequestBody BookDTO dto) {
        return service.addBook(dto);
    }

    @PutMapping("/{id}")
    public BookDTO updateBook(
            @PathVariable Long id,
            @RequestBody BookDTO dto) {

        return service.updateBook(id, dto);
    }

    @DeleteMapping("/{id}")
    public String deleteBook(@PathVariable Long id) {
        service.deleteBook(id);
        return "Book deleted successfully";
    }
}

