package com.expense.expense_tracker.dto.response;

public record CreatedExpenseResponse(ExpenseResponse expenseResponse, boolean alreadyExisted) {
}
