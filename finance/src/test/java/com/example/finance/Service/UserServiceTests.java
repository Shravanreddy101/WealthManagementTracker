package com.example.finance.Service;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.finance.DTO.LoginRequestDTO;
import com.example.finance.DTO.UserDTO;
import com.example.finance.Entity.User;
import com.example.finance.Repository.UserRepository;

@SpringBootTest
public class UserServiceTests {
    
    @Autowired
    private UserRepository userRepository;


    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @Test
    void testCreateUserSuccess() throws Exception {
        UserDTO dto = userService.createUser("Shravan","pass123", "shravanreddytx@gmail.com");
    
        User user = userRepository.findByEmail(dto.getEmail()).orElseThrow(() -> new Exception("Error saving user"));

        assertNotNull(user);
        assertEquals(dto.getId(), user.getId());
        System.out.println(user.toString());
    }

    @Test
    void testCreateUser_ExistingEmail(){
        User user = new User();
        user.setEmail("shravan@gmail.com");
        user.setUsername("Shravan");
        user.setPassword("pass123");
        userRepository.save(user);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userService.createUser("Yashvi", "pass123", "shravan@gmail.com");
        });

        assertEquals("Email already exists", exception.getMessage());
        System.out.println(exception.getMessage());
    }



    @Test
    void testUserLogin() throws Exception{
        User user = new User();
        user.setEmail("shravan@gmail.com");
        user.setUsername("Shravan");
        user.setPassword(passwordEncoder.encode("pass123"));
        userRepository.save(user);

        LoginRequestDTO dto = new LoginRequestDTO();
        dto.setUsername("Shravan");
        dto.setPassword("pass123");

        User user1 = userRepository.findByUsername(dto.getUsername()).orElseThrow(() -> new Exception("Username not found"));

        assertNotNull(user1);
        assertEquals(user1.getUsername(), dto.getUsername());
        assertTrue(passwordEncoder.matches(dto.getPassword(), user1.getPassword()));

        System.out.println(user1.toString());
        System.out.println(user1.getPassword());
        System.out.println(dto.getPassword());
    }


}
