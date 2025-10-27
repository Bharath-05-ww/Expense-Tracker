package com.example.demo.ExpenseRepository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.ExpenseEntity.BudgetEntity;
import java.util.List;

public interface BudgetRepo extends JpaRepository<BudgetEntity, Long> {
    BudgetEntity findByCategoryAndUserId(String category, Long userId);
    List<BudgetEntity> findByUserId(Long userId);
}
