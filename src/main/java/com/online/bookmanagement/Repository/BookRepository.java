package com.online.bookmanagement.Repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.online.bookmanagement.entity.Book;

public interface BookRepository
        extends JpaRepository<Book, Long> {
}
