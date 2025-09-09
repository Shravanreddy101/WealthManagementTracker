package com.example.finance.Service;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.finance.DTO.UserDTO;
import com.example.finance.Entity.User;
import com.example.finance.Repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceTests {
    

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    

    @Test
    void testCreateUserSuccess() {
        String username = "Shravan";
        String email = "shravan@example.com";
        String password = "pass123";

        // mock repository to return empty when checking for existing email
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // mock password encoder
        when(passwordEncoder.encode(password)).thenReturn("encodedPass");

        // call the method
        UserDTO userDTO = userService.createUser(username, password, email);

        // verify save was called
        verify(userRepository, times(1)).save(any(User.class));

        // assertions
        assertEquals(username, userDTO.getUsername());
        assertEquals(email, userDTO.getEmail());


        System.out.println("Users password: " + userDTO.getPassword());
    }


}
