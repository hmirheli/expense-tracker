package com.expense.expense_tracker.controller;

import com.expense.expense_tracker.config.CurrentUserId;
import com.expense.expense_tracker.dto.request.ExpenseRequest;
import com.expense.expense_tracker.dto.response.CreatedExpenseResponse;
import com.expense.expense_tracker.dto.response.ExpenseResponse;
import com.expense.expense_tracker.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getUserExpenses(@CurrentUserId Long userId) {
        return ResponseEntity.ok(expenseService.getUserExpenses(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponse> getExpenseById(@CurrentUserId Long userId, @PathVariable Long id) {
        return ResponseEntity.ok(expenseService.getExpenseById(userId, id));
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(@CurrentUserId Long userId,
                                                         @RequestHeader("Idempotency-Key") String key,
                                                         @Valid @RequestBody ExpenseRequest expenseRequest) {
        if (key.isBlank() || expenseRequest == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Idempotency-Key must be 1 to 100 characters");
        }
        CreatedExpenseResponse result = expenseService.createExpense(userId, key, expenseRequest);
        HttpStatus status = result.alreadyExisted() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(result.expenseResponse());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponse> updateExpense(@CurrentUserId Long userId, @PathVariable Long id,
                                                         @Valid @RequestBody ExpenseRequest expenseRequest) {
        return ResponseEntity.ok(expenseService.updateExpense(userId, id, expenseRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@CurrentUserId Long userId, @PathVariable Long id) {
        expenseService.deleteExpense(userId, id);
        return ResponseEntity.noContent().build();
    }
}
