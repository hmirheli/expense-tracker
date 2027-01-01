package com.expense.expense_tracker.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "expenses")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private Long userId;

    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    private String description;

    @Column(name = "spent_at", nullable = false)
    private LocalDate spentAt;

    @Column(name = "idempotency_key", nullable = false, updatable = false)
    private String idempotencyKey;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Expense(Long userId, Long categoryId, BigDecimal amount,
                   String description, LocalDate spentAt, String idempotencyKey) {
        this.userId = userId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.description = description;
        this.spentAt = spentAt;
        this.idempotencyKey = idempotencyKey;
    }

    public void changeDetails(Long categoryId,BigDecimal amount, String description, LocalDate spentAt) {
        this.categoryId = categoryId;
        this.amount = amount;
        this.description = description;
        this.spentAt = spentAt;
    }
}
