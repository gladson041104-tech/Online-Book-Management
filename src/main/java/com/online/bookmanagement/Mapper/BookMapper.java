package com.online.bookmanagement.Mapper;

import com.online.bookmanagement.DTO.BookDTO;
import com.online.bookmanagement.entity.*;

public class BookMapper {

    public static BookDTO toDTO(Book book) {

        return new BookDTO(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getPrice(),
                book.getQuantity()
        );
    }

    public static Book toEntity(BookDTO dto) {

        Book book = new Book();

        book.setId(dto.id());
        book.setTitle(dto.title());
        book.setAuthor(dto.author());
        book.setPrice(dto.price());
        book.setQuantity(dto.quantity());

        return book;
    }
}


