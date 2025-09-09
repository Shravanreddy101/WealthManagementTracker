package com.example.finance.Service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.example.finance.DTO.CategoryDTO;
import com.example.finance.Entity.Category;
import com.example.finance.Entity.User;
import com.example.finance.Repository.CategoryRepository;
import com.example.finance.Repository.UserRepository;

@DataJpaTest
@Import(CategoryService.class)
public class CategoryServiceTest {
    
    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserRepository userRepository;


    @Test
    void createCategory_ExistingCategory(){
        User user = new User();
        user.setUsername("Shravan");
        user.setPassword("pass123");
        user.setEmail("shravanreddytx@gmail.com");
        userRepository.save(user);


        Category category = new Category();
        category.setName("Shoes");
        category.setUser(user);
        categoryRepository.save(category);

        CategoryDTO dto = categoryService.createCategory("Shoes", user);
        
        assertEquals(category.getId(), dto.getId());
        assertEquals(category.getName(), dto.getName());

        
        List<Category> list = categoryRepository.findAll();
        assertEquals(1, list.size());


        System.out.println("1st Category ID: " + category.getId());
        System.out.println("1st Category Name: " + category.getName());
        
        System.out.println("New DTO Category Name: " + dto.getName());
        System.out.println("New DTO Category ID: " + dto.getId());

    }


    @Test
    void createCategory_NewCategory(){
        User user = new User();
        user.setUsername("Shravan");
        user.setPassword("pass123");
        user.setEmail("shravanreddytx@gmail.com");
        userRepository.save(user);


        Category category = new Category();
        category.setName("Shoes");
        category.setUser(user);
        categoryRepository.save(category);

        CategoryDTO dto = categoryService.createCategory("Groceries", user);
        
        boolean diffCategory = category.getId() != dto.getId();

        assertTrue(diffCategory);

        
        List<Category> list = categoryRepository.findAll();
        assertEquals(2, list.size());


        System.out.println("1st Category ID: " + category.getId());
        System.out.println("1st Category Name: " + category.getName());
        
        System.out.println("New DTO Category Name: " + dto.getName());
        System.out.println("New DTO Category ID: " + dto.getId());

    }
}
