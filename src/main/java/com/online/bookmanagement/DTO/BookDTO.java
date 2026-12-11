package com.online.bookmanagement.DTO;


public record BookDTO(
        Long id,
        String title,
        String author,
        double price,
        int quantity
) {
}

