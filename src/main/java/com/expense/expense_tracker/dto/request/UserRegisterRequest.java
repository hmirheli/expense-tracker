package com.expense.expense_tracker.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UserRegisterRequest(@NotBlank @Email @Size(max = 255) String email,
                                  @NotBlank @Size(min = 8, max = 72)
                                  @Pattern(regexp = "^[\\x20-\\x7E]*$", message = "must contain only English characters")
                                  String password) {
}
