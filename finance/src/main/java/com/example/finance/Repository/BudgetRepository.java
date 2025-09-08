package com.example.finance.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.finance.Entity.Budget;
import com.example.finance.Entity.User;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long>{

    List<Budget> findAllByUser(User user);

}
