package com.example.finance.Repository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.example.finance.Entity.User;

@DataJpaTest
public class UserRepositoryTests {
    
    @Autowired
    private UserRepository userRepository;


    @Test
    void userExistsByEmail(){

        User user = new User();
        user.setEmail("shravanreddytx@gmail.com");
        user.setPassword("pass123");
        user.setUsername("Shravan");

        userRepository.save(user);

        List<User> users = userRepository.findAll();
        users.forEach(System.out::println); 

        boolean exists = userRepository.existsByEmail(user.getEmail());

        assertTrue(exists);

    }
    
}
