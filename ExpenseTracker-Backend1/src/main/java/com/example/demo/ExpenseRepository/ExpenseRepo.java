package com.example.demo.ExpenseRepository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.ExpenseEntity.ExpenseEntity;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseRepo extends JpaRepository<ExpenseEntity,Long>{
      List<ExpenseEntity> findByUserId(Long userId);
      Optional<ExpenseEntity> findByIdAndUserId(Long id, Long userId);
      boolean existsByIdAndUserId(Long id, Long userId);
}
