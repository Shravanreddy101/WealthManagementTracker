package com.example.finance.Controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.finance.DTO.LoginRequestDTO;
import com.example.finance.DTO.UserDTO;
import com.example.finance.Entity.User;
import com.example.finance.Repository.UserRepository;
import com.example.finance.Service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/users")
public class UserController {
    
    @Autowired
    private final UserService userService;
    private final UserRepository userRepository;
    private final AuthenticationManager authenticationManager;

    public UserController(UserService userService, UserRepository userRepository, AuthenticationManager authenticationManager){
        this.userService = userService;
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
    }


    @PostMapping("/create")
    public ResponseEntity<UserDTO> createUser(@RequestBody User user, HttpServletRequest request) {
        UserDTO userDTO = userService.createUser(user.getUsername(),user.getPassword(), user.getEmail());

        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user.getUsername(), user.getPassword());
        Authentication authentication = authenticationManager.authenticate(auth);
        SecurityContextHolder.getContext().setAuthentication(authentication);

        HttpSession session = request.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, SecurityContextHolder.getContext());

        return ResponseEntity.ok(userDTO);
    }









    @PostMapping("/login")
    public ResponseEntity<UserDTO> login(@RequestBody LoginRequestDTO loginDTO, HttpServletRequest request) throws Exception {
    UsernamePasswordAuthenticationToken authToken =
            new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword());

    Authentication auth = authenticationManager.authenticate(authToken);
    SecurityContextHolder.getContext().setAuthentication(auth);

    HttpSession session = request.getSession(true);
    session.setAttribute(
        HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
        SecurityContextHolder.getContext()
    );

    User loggedUser = userRepository.findByUsername(loginDTO.getUsername())
            .orElseThrow(() -> new Exception("User not found"));
    return ResponseEntity.ok(loggedUser.getDTO());
    }



    

    @PostMapping("/logout")
    public ResponseEntity<Map<String,String>> logout(HttpServletRequest request){
        HttpSession session = request.getSession(false);
        if(session != null){
            session.invalidate();
        }
        Map<String,String> map = new HashMap<>();
        map.put("message","Logged out successfully");

        SecurityContextHolder.clearContext();
        return ResponseEntity.ok().body(map);
    }



    @GetMapping("/search")
    public ResponseEntity<UserDTO> findUserByUsername(@RequestParam String username){
        UserDTO userDTO = userService.findByName(username);
        return ResponseEntity.ok().body(userDTO);
    }




    @GetMapping("/findUser/{id}")
    public ResponseEntity<UserDTO> findById(@PathVariable Long id) throws Exception{
        UserDTO userDTO = userService.findUserById(id);
        return ResponseEntity.ok().body(userDTO);
    }
}
