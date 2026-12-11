package com.example.librarymanagement.service;

import java.util.List;

import com.example.librarymanagement.dto.BookRequestDTO;
import com.example.librarymanagement.dto.BookResponseDTO;

public interface BookService {

    BookResponseDTO addBook(BookRequestDTO dto);

    List<BookResponseDTO> getAllBooks();

    BookResponseDTO getBookById(Long id);

    BookResponseDTO updateBook(Long id, BookRequestDTO dto);

    void deleteBook(Long id);

    List<BookResponseDTO> searchBooks(String title);
}
