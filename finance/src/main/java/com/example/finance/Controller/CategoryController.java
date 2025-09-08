package com.example.finance.Controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.finance.DTO.CategoryDTO;
import com.example.finance.Entity.User;
import com.example.finance.Repository.UserRepository;
import com.example.finance.Service.CategoryService;

@RestController
@RequestMapping("/category")
public class CategoryController {
    
    @Autowired
    private final CategoryService categoryService;
    private final UserRepository userRepository;

    public CategoryController(CategoryService categoryService, UserRepository userRepository){
        this.categoryService = categoryService;
        this.userRepository = userRepository;
    }

    
    @PostMapping("/create")
    public ResponseEntity<CategoryDTO> createCategory(@RequestBody String name, @AuthenticationPrincipal User user){
        CategoryDTO categoryDTO = categoryService.createCategory(name, user);
        return ResponseEntity.ok().body(categoryDTO);
    }


    @GetMapping("/getCategories")
    public ResponseEntity<List<CategoryDTO>> getCategories(Principal principal) throws Exception{
        if(principal == null){
            throw new Exception("No Logged in user found");
        }
        User user = userRepository.findByUsername(principal.getName()).orElseThrow(() -> new Exception("User not found"));
        List<CategoryDTO> dtoList = categoryService.getAllCategories(user);
        return ResponseEntity.ok().body(dtoList);
    }





}
