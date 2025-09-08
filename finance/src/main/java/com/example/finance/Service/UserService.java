package com.example.finance.Service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.finance.DTO.LoginRequestDTO;
import com.example.finance.DTO.UserDTO;
import com.example.finance.Entity.User;
import com.example.finance.Repository.UserRepository;

@Service
public class UserService {

    @Autowired
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public UserDTO createUser(String username, String password, String email){
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if(optionalUser.isPresent()){
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);

        userRepository.save(user);
        return user.getDTO();
    }


    public UserDTO login(LoginRequestDTO loginRequestDTO){
        Optional<User> optionalUser = userRepository.findByUsername(loginRequestDTO.getUsername());
        if(!optionalUser.isPresent()){
            throw new RuntimeException("Invalid Credentials");
        }
        else if(!passwordEncoder.matches(loginRequestDTO.getPassword(), optionalUser.get().getPassword())){
            throw new RuntimeException("Invalid Credentials");
        }
        User user = optionalUser.get();
        return user.getDTO();
    }



    public UserDTO findUserById(Long id) throws Exception{
        Optional<User> optionalUser = userRepository.findById(id);
        if(!optionalUser.isPresent()){
            throw new Exception("User not found");
        }
        User user = optionalUser.get();
        return user.getDTO();
    }



    public UserDTO findByName(String username){
        Optional<User> optionalUser = userRepository.findByUsername(username);
        if(optionalUser.isPresent()){
            User user = optionalUser.get();
            return user.getDTO();
        }
        return null;
    }





}
