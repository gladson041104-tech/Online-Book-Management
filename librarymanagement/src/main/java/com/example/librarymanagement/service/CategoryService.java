package com.example.librarymanagement.service;

import com.example.librarymanagement.dto.CategoryRequestDTO;
import com.example.librarymanagement.dto.CategoryResponseDTO;
import com.example.librarymanagement.entity.Category;
import com.example.librarymanagement.exception.ResourceNotFoundException;
import com.example.librarymanagement.repository.BookRepository;
import com.example.librarymanagement.repository.CategoryRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    private final BookRepository books;

    public CategoryService(CategoryRepository categoryRepository,
                           BookRepository books) {
        this.books = books;
        this.categoryRepository = categoryRepository;
    }

    public CategoryResponseDTO addCategory(CategoryRequestDTO dto) {

        if (categoryRepository.existsByNameIgnoreCase(dto.getName().trim())) {
            throw new IllegalArgumentException("Category already exists");
        }

        Category category = new Category(
                dto.getName().trim(),
                dto.getDescription()
        );

        return toDTO(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponseDTO getCategoryById(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Category not found: " + id));

        return toDTO(category);
    }

    public CategoryResponseDTO updateCategory(
            Long id, CategoryRequestDTO dto) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Category not found: " + id));

        categoryRepository.findByNameIgnoreCase(dto.getName().trim())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new IllegalArgumentException(
                            "Category name already exists");
                });

        String nextName = dto.getName().trim();
        books.findByCategoryIgnoreCase(category.getName()).forEach(b -> b.setCategory(nextName));
        category.setName(nextName);
        category.setDescription(dto.getDescription());

        return toDTO(categoryRepository.save(category));
    }

    public void deleteCategory(Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Category not found: " + id));

        if (!books.findByCategoryIgnoreCase(category.getName()).isEmpty()) {
            throw new IllegalArgumentException("Reassign the books in this category before deleting it.");
        }
        categoryRepository.delete(category);
    }

    private CategoryResponseDTO toDTO(Category category) {

        CategoryResponseDTO dto = new CategoryResponseDTO();

        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setDescription(category.getDescription());

        return dto;
    }
}
