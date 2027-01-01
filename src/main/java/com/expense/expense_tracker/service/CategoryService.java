package com.expense.expense_tracker.service;

import com.expense.expense_tracker.dto.request.CategoryRequest;
import com.expense.expense_tracker.dto.response.CategoryResponse;
import com.expense.expense_tracker.entity.Category;
import com.expense.expense_tracker.exception.DuplicateResourceException;
import com.expense.expense_tracker.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<CategoryResponse> getUserCategories(Long userId) {
        return categoryRepository.findByUserIdOrderByName(userId)
                .stream()
                .map(this::toCategoryResponse)
                .toList();
    }

    public CategoryResponse createCategory(Long userId, CategoryRequest request) {
        return save(new Category(userId, request.name()));
    }

    private CategoryResponse save(Category category) {
        try {
            Category saved = categoryRepository.saveAndFlush(category);
            return toCategoryResponse(saved);

        } catch (DataIntegrityViolationException e) {
            throw new DuplicateResourceException("Category already exists");
        }
    }

    private CategoryResponse toCategoryResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }
}
