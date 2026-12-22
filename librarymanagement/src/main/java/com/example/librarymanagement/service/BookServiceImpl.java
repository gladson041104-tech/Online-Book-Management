package com.example.librarymanagement.service;

import com.example.librarymanagement.dto.*;
import com.example.librarymanagement.entity.Book;
import com.example.librarymanagement.entity.Category;
import com.example.librarymanagement.exception.ResourceNotFoundException;
import com.example.librarymanagement.mapper.BookMapper;
import com.example.librarymanagement.repository.BookRepository;
import com.example.librarymanagement.repository.CategoryRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final CategoryRepository categories;

    public BookServiceImpl(
            BookRepository bookRepository,
            BookMapper bookMapper,
            CategoryRepository categories) {
        this.categories = categories;
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    private void normalize(BookRequestDTO dto) {
        dto.setIsbn(dto.getIsbn().trim());
        dto.setTitle(dto.getTitle().trim());
        dto.setAuthor(dto.getAuthor().trim());
        String category = dto.getCategory() == null ? "" : dto.getCategory().trim();
        if (category.length() > 100) throw new IllegalArgumentException("Category is too long");
        if (!category.isEmpty()) {
            var record = categories.findByNameIgnoreCase(category)
                    .orElseGet(() -> categories.save(new Category(category, "")));
            dto.setCategory(record.getName());
        } else {
            dto.setCategory("");
        }
    }

    @Override
    public BookResponseDTO addBook(BookRequestDTO dto) {

        normalize(dto);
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

        Book book = bookRepository.lockById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException("Book not found: " + id)
            );

        normalize(dto);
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

        Book book = bookRepository.lockById(id)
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

    @Override
    @Transactional(readOnly = true)
    public Page<BookResponseDTO> searchBooksByKeyword(
            String keyword, Pageable pageable) {
        return bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrIsbnContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                        keyword, keyword, keyword, keyword, pageable)
                .map(bookMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookResponseDTO> getAvailableBooks(Pageable pageable) {
        return bookRepository
                .findByAvailableCopiesGreaterThan(0, pageable)
                .map(bookMapper::toDTO);
    }

}
