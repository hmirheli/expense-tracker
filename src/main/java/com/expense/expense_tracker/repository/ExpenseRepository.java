package com.expense.expense_tracker.repository;

import com.expense.expense_tracker.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserIdOrderBySpentAtDescIdDesc(Long userId);

    Optional<Expense> findByIdAndUserId(Long id, Long userId);

    Optional<Expense> findByUserIdAndIdempotencyKey(Long userId, String idempotencyKey);
}
