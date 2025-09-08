package com.example.finance.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.finance.Entity.Category;
import com.example.finance.Entity.Transaction;
import com.example.finance.Entity.User;


@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByUserAndCategory(User user, Category category);
    

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user = :user AND t.type = 'INCOME'")
    BigDecimal getTotalIncome(@Param("user") User user);


    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user = :user AND t.type = 'EXPENSE'")
    BigDecimal getTotalExpenses(@Param("user") User user);

    
    List<Transaction> findByUser(User user);



    Optional<Transaction> findByIdAndUser(Long id, User user);


    void deleteByIdAndUser(Long id, User user);


}
