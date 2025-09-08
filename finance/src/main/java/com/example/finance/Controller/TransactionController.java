package com.example.finance.Controller;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.finance.DTO.TransactionDTO;
import com.example.finance.Entity.User;
import com.example.finance.Repository.UserRepository;
import com.example.finance.Service.TransactionService;

@RestController
@RequestMapping("/transactions")
public class TransactionController {
    
    @Autowired
    private final TransactionService transactionService;
    private final UserRepository userRepository;

    public TransactionController(TransactionService transactionService, UserRepository userRepository){
        this.transactionService = transactionService;
        this.userRepository = userRepository;
    }

    
    @PostMapping("/create")
    public ResponseEntity<TransactionDTO> createTransaction(@RequestBody TransactionDTO transactionDTO, Principal principal) throws Exception {
    if (principal == null) {
        throw new Exception("No logged-in user found");
    }
    User loggedUser = userRepository.findByUsername(principal.getName())
        .orElseThrow(() -> new Exception("User not found"));
    return ResponseEntity.ok(transactionService.createTransaction(transactionDTO, loggedUser));
    }



    @GetMapping("/getTransactions")
    public ResponseEntity<List<TransactionDTO>> getTransactions(Principal principal) throws Exception{

        if(principal == null){
            throw new Exception("User not found");
        }

        User user = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new Exception("User not found"));
        List<TransactionDTO> list = transactionService.getTransactions(user);
        return ResponseEntity.ok().body(list);
    }




    @GetMapping("/totals")
    public ResponseEntity<Map<String, BigDecimal>> getTotals(Principal principal) throws Exception{
        if(principal == null){
            throw new Exception("User not found");
        }
        User user = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new Exception("User doesn't exist"));

        BigDecimal income = transactionService.getTotalIncome(user);
        BigDecimal expenses = transactionService.getTotalExpenses(user);

        Map<String, BigDecimal> map = new HashMap<>();
        map.put("income", income);
        map.put("expenses", expenses);

        return ResponseEntity.ok().body(map);
    }



    @DeleteMapping("/delete/{id}")
    public void deleteTransaction(@PathVariable Long id, Principal principal) throws Exception{
        User user = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new Exception("User not found"));
        transactionService.deleteTransaction(id, user);
    }


    @PatchMapping("/update/{id}")
    public ResponseEntity<TransactionDTO> updateTransaction(@PathVariable Long id, Principal principal, @RequestBody TransactionDTO transactionDTO) throws Exception{
        User user = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new Exception("User not found"));
        TransactionDTO dto = transactionService.updateTransaction(id, user, transactionDTO);
        return ResponseEntity.ok().body(dto);
    }


    @GetMapping("/findById/{id}")
    public ResponseEntity<TransactionDTO> findbyId(@PathVariable Long id, Principal principal) throws Exception{
        User user = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new Exception("User not found"));
        TransactionDTO transactionDTO = transactionService.getTransactionById(id, user);
        return ResponseEntity.ok().body(transactionDTO);
    }
    

}
