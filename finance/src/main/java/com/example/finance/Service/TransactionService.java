package com.example.finance.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.finance.DTO.TransactionDTO;
import com.example.finance.Entity.Category;
import com.example.finance.Entity.Transaction;
import com.example.finance.Entity.User;
import com.example.finance.Repository.CategoryRepository;
import com.example.finance.Repository.TransactionRepository;
import com.example.finance.Repository.UserRepository;
import com.example.finance.TransactionType;

@Service
public class TransactionService {

    @Autowired
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public TransactionService(TransactionRepository transactionRepository, CategoryRepository categoryRepository, UserRepository userRepository){
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }




    public TransactionDTO createTransaction(TransactionDTO dto, User user) throws Exception{
        Category category;
        if(dto.getCategoryId() != null && (dto.getNewCategoryName() == null || dto.getNewCategoryName().trim().isEmpty())){
            Optional<Category> optionalCategory = categoryRepository.findById(dto.getCategoryId());
                category = optionalCategory.get(); 
        }
        else if(dto.getNewCategoryName() != null && !dto.getNewCategoryName().trim().isEmpty()){
            category = new Category();
            category.setName(dto.getNewCategoryName());
            category.setUser(user);
            categoryRepository.save(category);
        }
        else{
            throw new Exception("Category must be provided");
        }

        String type = dto.getType().toUpperCase();
        try {
            TransactionType transactionType = TransactionType.valueOf(type);
        } 
        catch (IllegalArgumentException e) {
            throw new Exception("Invalid transaction type. Choose INCOME or EXPENSE");
        }

        BigDecimal amount = dto.getAmount();
        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0){
            throw new Exception("Amount must be greater than 0");
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate localDate = LocalDate.parse(dto.getDate(), formatter);

        Transaction transaction = new Transaction();
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setDescription(dto.getDescription());
        transaction.setDate(localDate);
        transaction.setUser(user);
        transaction.setCategory(category);

        transactionRepository.save(transaction);
        return transaction.getDTO();
    }




    public BigDecimal getTotalIncome(User user){
        return transactionRepository.getTotalIncome(user) != null ? transactionRepository.getTotalIncome(user) : BigDecimal.ZERO;
    }



    public BigDecimal getTotalExpenses(User user){
        return transactionRepository.getTotalExpenses(user) != null ? transactionRepository.getTotalExpenses(user) : BigDecimal.ZERO;
    }




    public List<TransactionDTO> getTransactions(User user){
        List<Transaction> list = transactionRepository.findByUser(user);
        List<TransactionDTO> dtoList = list.stream().map(Transaction::getDTO).collect(Collectors.toList());
        return dtoList;
    }


    @Transactional
    public void deleteTransaction(Long id, User user){
        transactionRepository.deleteByIdAndUser(id, user);
    }


    @Transactional
    public TransactionDTO updateTransaction(Long id, User user, TransactionDTO transactionDTO) throws Exception{
        Optional<Transaction> optionalTransaction = transactionRepository.findByIdAndUser(id, user);
        if(!optionalTransaction.isPresent()){
            throw new Exception("Transaction not found");
        }


        Category category = categoryRepository.findById(transactionDTO.getCategoryId()).orElseThrow(() -> new Exception("Category not found"));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate localDate = LocalDate.parse(transactionDTO.getDate(), formatter);


        Transaction transaction = optionalTransaction.get();
        transaction.setAmount(transactionDTO.getAmount());
        transaction.setCategory(category);
        transaction.setDate(localDate);
        transaction.setUser(user);
        transaction.setDescription(transactionDTO.getDescription());

        transactionRepository.save(transaction);

        return transaction.getDTO();
    }


    public TransactionDTO getTransactionById(Long id, User user) throws Exception {
        Transaction transaction = transactionRepository
        .findByIdAndUser(id, user)
        .orElseThrow(() -> new Exception("Transaction not found"));

        return transaction.getDTO();
    }

}
