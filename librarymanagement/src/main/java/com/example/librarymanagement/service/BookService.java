package com.example.librarymanagement.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.librarymanagement.dto.BookRequestDTO;
import com.example.librarymanagement.dto.BookResponseDTO;

public interface BookService {

    BookResponseDTO addBook(BookRequestDTO dto);

    List<BookResponseDTO> getAllBooks();

    BookResponseDTO getBookById(Long id);

    BookResponseDTO updateBook(Long id, BookRequestDTO dto);

    void deleteBook(Long id);

    List<BookResponseDTO> searchBooks(String title);

    Page<BookResponseDTO> searchBooksByKeyword(
            String keyword, Pageable pageable);

    Page<BookResponseDTO> getAvailableBooks(Pageable pageable);
}
