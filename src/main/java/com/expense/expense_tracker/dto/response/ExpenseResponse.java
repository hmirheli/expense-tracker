package com.expense.expense_tracker.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponse(Long id, Long categoryId, BigDecimal amount,
                              String description, LocalDate spentAt) {
}
