package com.example.finance.Controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.finance.DTO.BudgetDTO;
import com.example.finance.Entity.User;
import com.example.finance.Repository.UserRepository;
import com.example.finance.Service.BudgetService;

@RestController
@RequestMapping("/budgets")
public class BudgetController {
    
    @Autowired
    private final BudgetService budgetService;
    private final UserRepository userRepository;

    public BudgetController(BudgetService budgetService,UserRepository userRepository){
        this.budgetService = budgetService;
        this.userRepository = userRepository;
    }


    @PostMapping("/create")
    public ResponseEntity<BudgetDTO> createBudget(@RequestBody BudgetDTO budgetDTO, Principal principal) throws Exception{
        if(principal == null){
            throw new Exception("User not found");
        }
        User user = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new Exception("User not found"));
        return ResponseEntity.ok().body(budgetService.createBudget(budgetDTO, user));
    }



    @GetMapping("/getBudgets")
    public ResponseEntity<List<BudgetDTO>> getBudgets(Principal principal) throws Exception{
        if(principal == null){
            throw new Exception("User not found");
        }

        User user = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new Exception("User not found"));
        return ResponseEntity.ok().body(budgetService.getBudgets(user));

    }
}
