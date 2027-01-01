package com.expense.expense_tracker.service;

import com.expense.expense_tracker.dto.request.ExpenseRequest;
import com.expense.expense_tracker.dto.response.CreatedExpenseResponse;
import com.expense.expense_tracker.dto.response.ExpenseResponse;
import com.expense.expense_tracker.entity.Expense;
import com.expense.expense_tracker.exception.DuplicateResourceException;
import com.expense.expense_tracker.exception.NotFoundException;
import com.expense.expense_tracker.repository.CategoryRepository;
import com.expense.expense_tracker.repository.ExpenseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getUserExpenses(Long userId) {
        return expenseRepository.findByUserIdOrderBySpentAtDescIdDesc(userId)
                .stream().map(this::toExpenseResponse).toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(Long userId, Long expenseId) {
        return toExpenseResponse(findExpenseByIdAndUserId(userId, expenseId));
    }

    @Transactional
    public CreatedExpenseResponse createExpense(Long userId, String key, ExpenseRequest request) {
        Optional<Expense> existing = expenseRepository.findByUserIdAndIdempotencyKey(userId, key);
        if (existing.isPresent()) {
            return returnExistingExpense(existing.get(), request);
        }
        checkCategory(userId, request.categoryId());
        try {
            Expense saved = expenseRepository.saveAndFlush(new Expense(
                    userId, request.categoryId(), request.amount(), request.description(), request.spentAt(), key));
            return new CreatedExpenseResponse(toExpenseResponse(saved), false);

        } catch (DataIntegrityViolationException e) {
            return returnExistingExpense(expenseRepository.findByUserIdAndIdempotencyKey(userId, key)
                    .orElseThrow(() -> e), request);
        }
    }

    @Transactional
    public ExpenseResponse updateExpense(Long userId, Long expenseId, ExpenseRequest request) {
        Expense expense = findExpenseByIdAndUserId(userId, expenseId);
        checkCategory(userId, request.categoryId());
        expense.changeDetails(request.categoryId(), request.amount(), request.description(), request.spentAt());
        return toExpenseResponse(expenseRepository.saveAndFlush(expense));
    }

    @Transactional
    public void deleteExpense(Long userId, Long expenseId) {
        expenseRepository.delete(findExpenseByIdAndUserId(userId, expenseId));
    }

    private CreatedExpenseResponse returnExistingExpense(Expense expense, ExpenseRequest request) {
        boolean alreadyExisted = expense.getCategoryId().equals(request.categoryId())
                && expense.getAmount().compareTo(request.amount()) == 0
                && Objects.equals(expense.getDescription(), request.description())
                && expense.getSpentAt().equals(request.spentAt());

        if (!alreadyExisted) {
            throw new DuplicateResourceException("Idempotency-key was used with different data");
        }
        return new CreatedExpenseResponse(toExpenseResponse(expense), true);
    }

    private Expense findExpenseByIdAndUserId(Long userId, Long id) {
        return expenseRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Expense not found"));
    }

    private void checkCategory(Long userId, Long categoryId) {
        if (!categoryRepository.existsByIdAndUserId(categoryId, userId)) {
            throw new NotFoundException("Category not found");
        }
    }

    private ExpenseResponse toExpenseResponse(Expense expense) {
        return new ExpenseResponse(expense.getId(), expense.getCategoryId(),
                expense.getAmount(), expense.getDescription(), expense.getSpentAt());
    }
}
