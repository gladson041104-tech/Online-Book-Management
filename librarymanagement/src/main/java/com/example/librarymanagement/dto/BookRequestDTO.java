package com.example.librarymanagement.dto;

import jakarta.validation.constraints.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;

public class BookRequestDTO {

    @NotBlank(message = "Title is required")
    @Size(max=255)
    private String title;

    @NotBlank(message = "Author is required")
    @Size(max=255)
    private String author;

    @NotBlank(message = "ISBN is required")
    @Size(max=255)
    private String isbn;

    private String category;

    @NotNull
    @Min(0)
    @Max(1000000)
    private Integer totalCopies;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(Integer totalCopies) {
        this.totalCopies = totalCopies;
    }
}
