package com.example.finance.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.finance.Entity.Category;
import com.example.finance.Entity.User;



@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    Optional<Category> findById(Long id);

    Optional<Category> findByNameAndUser(String name, User user);

    Optional<Category> findByUserId(Long id);

    List<Category> findByUser(User user);
}
