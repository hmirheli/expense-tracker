package com.expense.expense_tracker.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;
import lombok.NonNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseRequest(@NonNull Long categoryId,
                             @NonNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal amount,
                             @Size(max = 255)
                             String description,
                             @NonNull
                             LocalDate spentAt) {
}
