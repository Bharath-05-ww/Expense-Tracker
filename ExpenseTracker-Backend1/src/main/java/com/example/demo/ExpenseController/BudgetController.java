package com.example.demo.ExpenseController;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.ExpenseEntity.BudgetEntity;
import com.example.demo.ExpenseRepository.BudgetRepo;
import com.example.demo.auth.AuthUtil;
import com.example.demo.auth.UserEntity;

@RestController
@RequestMapping("/api/budgets")
@CrossOrigin(origins = "*") 
public class BudgetController {

    @Autowired
    private BudgetRepo budgetRepository;
    @Autowired
    private AuthUtil authUtil;

    @GetMapping
    public List<BudgetEntity> getAllBudgets() {
        UserEntity u = authUtil.getCurrentUserOrThrow();
        return budgetRepository.findByUserId(u.getId());
    }

    @PostMapping
    public BudgetEntity addBudget(@RequestBody BudgetEntity budget) {
        UserEntity u = authUtil.getCurrentUserOrThrow();
        BudgetEntity existing = budgetRepository.findByCategoryAndUserId(budget.getCategory(), u.getId());
        if (existing != null) {
            existing.setAmount(budget.getAmount());
            existing.setUserId(u.getId());
            return budgetRepository.save(existing);
        }
        budget.setUserId(u.getId());
        return budgetRepository.save(budget);
    }

    @DeleteMapping("/{id}")
    public void deleteBudget(@PathVariable Long id) {
        UserEntity u = authUtil.getCurrentUserOrThrow();
        // naive ownership enforcement: load and check
        budgetRepository.findById(id).ifPresent(b -> {
            if (b.getUserId() != null && b.getUserId().equals(u.getId())) {
                budgetRepository.deleteById(id);
            }
        });
    }
}
