package com.expense.expense_tracker.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(@NotBlank String email,
                           @NotBlank @Size(max = 72)
                           @Pattern(regexp = "^[\\x20-\\x7E]*$", message = "must contain only English characters")
                           String password) {
}
