package com.online.bookmanagement.Service;

import org.springframework.stereotype.Service;

import com.online.bookmanagement.DTO.BookDTO;
import com.online.bookmanagement.Mapper.BookMapper;
import com.online.bookmanagement.Repository.BookRepository;
import com.online.bookmanagement.entity.Book;
import com.online.bookmanagement.exception.ResourceNotFoundException;

import java.util.List;

@Service
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<BookDTO> getAllBooks() {

        return repository.findAll()
                .stream()
                .map(BookMapper::toDTO)
                .toList();
    }

    public BookDTO getBookById(Long id) {

        Book book = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Book not found"));

        return BookMapper.toDTO(book);
    }

    public BookDTO addBook(BookDTO dto) {

        Book book = BookMapper.toEntity(dto);

        return BookMapper.toDTO(
                repository.save(book));
    }

    public BookDTO updateBook(Long id, BookDTO dto) {

        Book book = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Book not found"));

        book.setTitle(dto.title());
        book.setAuthor(dto.author());
        book.setPrice(dto.price());
        book.setQuantity(dto.quantity());

        return BookMapper.toDTO(
                repository.save(book));
    }

    public void deleteBook(Long id) {

        repository.deleteById(id);
    }
}

