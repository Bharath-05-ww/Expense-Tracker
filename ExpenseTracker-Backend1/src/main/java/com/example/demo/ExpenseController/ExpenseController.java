package com.example.demo.ExpenseController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.ExpenseEntity.ExpenseEntity;
import com.example.demo.ExpenseRepository.ExpenseRepo;
import com.example.demo.auth.AuthUtil;
import com.example.demo.auth.UserEntity;

@RestController
@CrossOrigin(origins = "*")
public class ExpenseController {
   
    private ExpenseRepo expenserepo;
    private final AuthUtil authUtil;
    
    public ExpenseController(ExpenseRepo expenserepo, AuthUtil authUtil) {
        this.expenserepo = expenserepo;
        this.authUtil = authUtil;
    }
	
    @GetMapping("/api/expenses")
    public List<ExpenseEntity> getAllExpense(){
        UserEntity u = authUtil.getCurrentUserOrThrow();
        return expenserepo.findByUserId(u.getId());
    }
    @GetMapping("/api/expenses/{id}")
    public ResponseEntity<ExpenseEntity> getByExpense(@PathVariable("id") Long id) {
        UserEntity u = authUtil.getCurrentUserOrThrow();
        return expenserepo.findByIdAndUserId(id, u.getId()).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
	
    @PostMapping("/api/expenses")
    public ResponseEntity<ExpenseEntity> createExpense(@RequestBody ExpenseEntity e){
        UserEntity u = authUtil.getCurrentUserOrThrow();
        e.setUserId(u.getId());
        ExpenseEntity saved=expenserepo.save(e);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
	
    @PutMapping("/api/update/{id}")
    public ResponseEntity<ExpenseEntity> updateExpense(@RequestBody ExpenseEntity e,@PathVariable("id") Long id){
        UserEntity u = authUtil.getCurrentUserOrThrow();
        return expenserepo.findByIdAndUserId(id, u.getId()).map(i->{
            i.setTitle(e.getTitle());
            i.setAmount(e.getAmount());
            i.setCategory(e.getCategory());
            i.setDate(e.getDate());
            i.setNotes(e.getNotes());
            // ensure user ownership unchanged
            i.setUserId(u.getId());
            return ResponseEntity.ok(expenserepo.save(i));
        }).orElse(ResponseEntity.notFound().build());
    }
	
    @DeleteMapping("api/delete/{id}")
    public ResponseEntity<ExpenseEntity> deleteExpense(@PathVariable("id") Long id){
        UserEntity u = authUtil.getCurrentUserOrThrow();
        if(!expenserepo.existsByIdAndUserId(id, u.getId())) {
            return ResponseEntity.notFound().build();
        }
        expenserepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
	
    @GetMapping("/api/expenses/summary")
    public Map<String, Object> getExpenseSummary() {
        UserEntity u = authUtil.getCurrentUserOrThrow();
        List<ExpenseEntity> expenses = expenserepo.findByUserId(u.getId());

        double totalIncome = expenses.stream()
                .filter(e -> e.getType() != null && e.getType().equalsIgnoreCase("income"))
                .mapToDouble(ExpenseEntity::getAmount)
                .sum();

        double totalExpense = expenses.stream()
                .filter(e -> e.getType() != null && e.getType().equalsIgnoreCase("expense"))
                .mapToDouble(ExpenseEntity::getAmount)
                .sum();

        double balance = totalIncome - totalExpense;

        Map<String, Double> categoryBreakdown = expenses.stream()
                .filter(e -> e.getType() != null && e.getType().equalsIgnoreCase("expense"))
                .collect(Collectors.groupingBy(
                        ExpenseEntity::getCategory,
                        Collectors.summingDouble(ExpenseEntity::getAmount)
                ));

        Map<String, Double> monthlyTrend = expenses.stream()
                .filter(e -> e.getDate() != null && e.getType() != null && e.getType().equalsIgnoreCase("expense"))
                .collect(Collectors.groupingBy(
                        e -> e.getDate().getYear() + "-" + String.format("%02d", e.getDate().getMonthValue()),
                        Collectors.summingDouble(ExpenseEntity::getAmount)
                ));

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalIncome", totalIncome);
        summary.put("totalExpense", totalExpense);
        summary.put("balance", balance);
        summary.put("categoryBreakdown", categoryBreakdown);
        summary.put("monthlyTrend", monthlyTrend);

        return summary;
    }

    @GetMapping("api/expenses/report")
    public List<ExpenseEntity> getExpenseReport() {
        UserEntity u = authUtil.getCurrentUserOrThrow();
        return expenserepo.findByUserId(u.getId());
    }
}
