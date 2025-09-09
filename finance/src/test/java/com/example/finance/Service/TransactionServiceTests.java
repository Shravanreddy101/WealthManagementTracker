package com.example.finance.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.example.finance.DTO.TransactionDTO;
import com.example.finance.Entity.Category;
import com.example.finance.Entity.Transaction;
import com.example.finance.Entity.User;
import com.example.finance.Repository.CategoryRepository;
import com.example.finance.Repository.TransactionRepository;
import com.example.finance.Repository.UserRepository;

@DataJpaTest
@Import(TransactionService.class)
public class TransactionServiceTests {
    
    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private CategoryRepository categoryRepository;


    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionService transactionService;


    @Test
    void createTransactionTest_ExistingCategory() throws Exception{
        User user = new User();
        user.setUsername("Shravan");
        user.setPassword("pass123");
        user.setEmail("shravanreddytx@gmail.com");
        userRepository.save(user);

        Category category = new Category();
        category.setName("Food");
        category.setUser(user);
        categoryRepository.save(category);



        TransactionDTO dto = new TransactionDTO();
        dto.setAmount(BigDecimal.valueOf(100.50));
        dto.setCategoryId(category.getId());
        dto.setDate("2025-09-10");
        dto.setDescription("Ate at domain");
        dto.setType("EXPENSE");
        


        TransactionDTO result = transactionService.createTransaction(dto, user);

        System.out.println("Expected category ID: " + category.getId());
        System.out.println("Actual category ID: " + result.getCategoryId());

        System.out.println("Expected category name: " + category.getName());
        System.out.println("Actual category name: " + result.getNewCategoryName());

        System.out.println("User Id " + category.getUser().getId());
        System.out.println("User email " + category.getUser().getEmail());

        assertEquals(category.getId(), result.getCategoryId());
        assertEquals(category.getName(), result.getNewCategoryName());
    }



    @Test
    void createTransactionTest_newCategory() throws Exception{
        User user = new User();
        user.setUsername("Shravan");
        user.setPassword("pass123");
        user.setEmail("shravanreddytx@gmail.com");
        userRepository.save(user);
        
        
        TransactionDTO dto = new TransactionDTO();
        dto.setAmount(BigDecimal.valueOf(100.50));
        dto.setNewCategoryName("Rent");
        dto.setDate("2025-09-10");
        dto.setDescription("Paid Rent");
        dto.setType("EXPENSE");
        
        TransactionDTO result = transactionService.createTransaction(dto, user);

        
        System.out.println("Actual category ID: " + result.getCategoryId());
        System.out.println("Actual category name: " + result.getNewCategoryName());
        System.out.println("Transaction ID: " + result.getId());


        assertNotNull(result.getCategoryId());
        assertNotNull(result.getNewCategoryName());
        assertEquals("Rent", result.getNewCategoryName());
        
    }


    @Test
    void createTransactionTest_AmountException() throws Exception{
        User user = new User();
        user.setUsername("Shravan");
        user.setPassword("pass123");
        user.setEmail("shravanreddytx@gmail.com");
        userRepository.save(user);
        
        
        TransactionDTO dto = new TransactionDTO();
        dto.setAmount(BigDecimal.valueOf(-50.00));
        dto.setNewCategoryName("Rent");
        dto.setDate("2025-09-10");
        dto.setDescription("Paid Rent");
        dto.setType("EXPENSE");
        
        Exception exception = assertThrows(Exception.class,() -> {
            transactionService.createTransaction(dto, user);
        });

        assertEquals("Amount must be greater than 0", exception.getMessage());
        
    }



    @Test
    void createTransactionTest_CategoryException() throws Exception{
        User user = new User();
        user.setUsername("Shravan");
        user.setPassword("pass123");
        user.setEmail("shravanreddytx@gmail.com");
        userRepository.save(user);
        
        
        TransactionDTO dto = new TransactionDTO();
        dto.setAmount(BigDecimal.valueOf(100.00));
        dto.setNewCategoryName(" ");
        dto.setDate("2025-09-10");
        dto.setDescription("Paid Rent");
        dto.setType("EXPENSE");
        
        Exception exception = assertThrows(Exception.class,() -> {
            transactionService.createTransaction(dto, user);
        });

        assertEquals("Category must be provided", exception.getMessage());
        System.out.println(exception.getMessage());
        
    }


    @Test
    void createTransactionTest_TypeException() throws Exception{
        User user = new User();
        user.setUsername("Shravan");
        user.setPassword("pass123");
        user.setEmail("shravanreddytx@gmail.com");
        userRepository.save(user);
        
        
        TransactionDTO dto = new TransactionDTO();
        dto.setAmount(BigDecimal.valueOf(100.00));
        dto.setNewCategoryName("Clothes");
        dto.setDate("2025-09-10");
        dto.setDescription("Shopping");
        dto.setType(" ");
        
        Exception exception = assertThrows(Exception.class,() -> {
            transactionService.createTransaction(dto, user);
        });

        assertEquals("Invalid transaction type. Choose INCOME or EXPENSE", exception.getMessage());
        System.out.println(exception.getMessage());
    }


    @Test
    void deleteTransaction_ByUser(){
        User user = new User();
        user.setUsername("Shravan");
        user.setPassword("pass123");
        user.setEmail("shravanreddytx@gmail.com");
        userRepository.save(user);

        Category category = new Category();
        category.setName("Food");
        category.setUser(user);
        categoryRepository.save(category);

        Transaction t = new Transaction();
        t.setAmount(BigDecimal.valueOf(100.00));
        t.setCategory(category);
        t.setDate(LocalDate.of(2025, 9, 10));
        t.setDescription("Shopping");
        t.setType("EXPENSE");
        t.setUser(user);

        transactionRepository.save(t);
        Long transactionId = t.getId();

        System.out.println("Transaction ID " + transactionId);

        boolean existsBefore = transactionRepository.findById(transactionId).isPresent();
        System.out.println(existsBefore);

        transactionService.deleteTransaction(transactionId, user);

        boolean existsAfter = transactionRepository.findById(transactionId).isPresent();
        System.out.println(existsAfter);

        //String after the boolean param is to display text if assertFalse returns true
        assertFalse(existsAfter, "Transaction Deleted Successfully");

    }



    @Test
    void updateTransaction() throws Exception{
        User user = new User();
        user.setUsername("Shravan");
        user.setPassword("pass123");
        user.setEmail("shravanreddytx@gmail.com");
        userRepository.save(user);

        Category category = new Category();
        category.setName("Food");
        category.setUser(user);
        categoryRepository.save(category);


        Category category1 = new Category();
        category1.setName("Vacation");
        category1.setUser(user);
        categoryRepository.save(category1);

        Transaction t = new Transaction();
        t.setAmount(BigDecimal.valueOf(100.00));
        t.setCategory(category);
        t.setDate(LocalDate.of(2025, 9, 10));
        t.setDescription("Shopping");
        t.setType("EXPENSE");
        t.setUser(user);

        transactionRepository.save(t);
        Long transactionId = t.getId();

        System.out.println("Transaction ID: " + transactionId);
        System.out.println("Amount: " + t.getAmount());
        System.out.println("Category ID: " + t.getCategory().getId());
        System.out.println("Category Name: " + t.getCategory().getName());
        System.out.println("Description: " + t.getDescription());
        System.out.println("Date: " + t.getDate());

        TransactionDTO dto = new TransactionDTO();
        dto.setAmount(BigDecimal.valueOf(50.00));
        dto.setCategoryId(category1.getId());
        dto.setDate("2025-09-15");
        dto.setDescription("Hawaii");
        dto.setType("EXPENSE");

        TransactionDTO dto1 = transactionService.updateTransaction(transactionId, user, dto);


        System.out.println("Transaction ID: " + dto1.getId());
        System.out.println("Amount: " + dto1.getAmount());
        System.out.println("Category ID: " + dto1.getCategoryId());
        System.out.println("Category Name: " + dto1.getNewCategoryName());
        System.out.println("Description: " + dto1.getDescription());
        System.out.println("Date: " + dto1.getDate());


        assertEquals("Vacation", dto1.getNewCategoryName());
        assertEquals(category1.getId(), dto1.getCategoryId());
        assertEquals(t.getId(), dto1.getId());

    }

}
