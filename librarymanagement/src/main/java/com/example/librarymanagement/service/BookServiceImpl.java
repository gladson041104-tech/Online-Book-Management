
package com.example.librarymanagement.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.librarymanagement.dto.*;
import com.example.librarymanagement.entity.Book;
import com.example.librarymanagement.exception.ResourceNotFoundException;
import com.example.librarymanagement.mapper.BookMapper;
import com.example.librarymanagement.repository.BookRepository;

@Service
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    public BookServiceImpl(
            BookRepository bookRepository,
            BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    public BookResponseDTO addBook(BookRequestDTO dto) {

        if (bookRepository.findByIsbn(dto.getIsbn()).isPresent()) {
            throw new IllegalArgumentException("ISBN already exists");
        }

        Book book = bookMapper.toEntity(dto);

        return bookMapper.toDTO(bookRepository.save(book));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> getAllBooks() {

        return bookRepository.findAll()
            .stream()
            .map(bookMapper::toDTO)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponseDTO getBookById(Long id) {

        Book book = bookRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Book not found: " + id)
            );

        return bookMapper.toDTO(book);
    }

    @Override
    public BookResponseDTO updateBook(
            Long id, BookRequestDTO dto) {

        Book book = bookRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Book not found: " + id)
            );

        bookRepository.findByIsbn(dto.getIsbn())
            .filter(existing -> !existing.getId().equals(id))
            .ifPresent(existing -> {
                throw new IllegalArgumentException(
                    "ISBN already exists"
                );
            });

        bookMapper.updateEntity(book, dto);

        return bookMapper.toDTO(bookRepository.save(book));
    }

    @Override
    public void deleteBook(Long id) {

        Book book = bookRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Book not found: " + id)
            );

        bookRepository.delete(book);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> searchBooks(String title) {

        return bookRepository
            .findByTitleContainingIgnoreCase(title)
            .stream()
            .map(bookMapper::toDTO)
            .toList();
    }
}

