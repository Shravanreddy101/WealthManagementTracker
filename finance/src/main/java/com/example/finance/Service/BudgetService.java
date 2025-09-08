package com.example.finance.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.finance.DTO.BudgetDTO;
import com.example.finance.Entity.Budget;
import com.example.finance.Entity.Category;
import com.example.finance.Entity.User;
import com.example.finance.Repository.BudgetRepository;
import com.example.finance.Repository.CategoryRepository;

@Service
public class BudgetService {

    @Autowired
    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;

    public BudgetService(BudgetRepository budgetRepository, CategoryRepository categoryRepository){
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
    }


    public BudgetDTO createBudget(BudgetDTO budgetDTO, User user) throws Exception{
        Optional<Category> categoryDTO = categoryRepository.findById(budgetDTO.getCategoryId());
        if(!categoryDTO.isPresent()){
            throw new Exception("Category not found");
        }
        Category category = categoryDTO.get();

        BigDecimal amount = budgetDTO.getAmount();
        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new Exception("Amount must be greater than 0");
        }

        int month = budgetDTO.getMonth();
        int year = budgetDTO.getYear();

        LocalDate startDate = LocalDate.of(year,month,1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());

        Budget budget = new Budget();
        budget.setStartDate(startDate);
        budget.setEndDate(endDate);
        budget.setAmount(amount);
        budget.setCategory(category);
        budget.setUser(user);

        budgetRepository.save(budget);
        return budget.getDTO();
    }



    public List<BudgetDTO> getBudgets(User user){
        List<Budget> budgetList = budgetRepository.findAllByUser(user);
        List<BudgetDTO> dtoList = budgetList.stream().map(Budget::getDTO).collect(Collectors.toList());
        return dtoList;
    }



}
