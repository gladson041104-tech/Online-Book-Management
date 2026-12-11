
package com.example.librarymanagement.mapper;

import org.springframework.stereotype.Component;

import com.example.librarymanagement.dto.BookRequestDTO;
import com.example.librarymanagement.dto.BookResponseDTO;
import com.example.librarymanagement.entity.Book;

@Component
public class BookMapper {

    public Book toEntity(BookRequestDTO dto) {

        Book book = new Book();

        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setCategory(dto.getCategory());
        book.setTotalCopies(dto.getTotalCopies());
        book.setAvailableCopies(dto.getTotalCopies());

        return book;
    }

    public BookResponseDTO toDTO(Book book) {

        BookResponseDTO dto = new BookResponseDTO();

        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setIsbn(book.getIsbn());
        dto.setCategory(book.getCategory());
        dto.setTotalCopies(book.getTotalCopies());
        dto.setAvailableCopies(book.getAvailableCopies());

        return dto;
    }

    public void updateEntity(Book book, BookRequestDTO dto) {

        int issuedCopies =
                book.getTotalCopies() - book.getAvailableCopies();

        if (dto.getTotalCopies() < issuedCopies) {
            throw new IllegalArgumentException(
                "Total copies cannot be less than issued copies"
            );
        }

        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setIsbn(dto.getIsbn());
        book.setCategory(dto.getCategory());
        book.setTotalCopies(dto.getTotalCopies());
        book.setAvailableCopies(
            dto.getTotalCopies() - issuedCopies
        );
    }
}
