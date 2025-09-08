package com.example.finance.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.finance.DTO.CategoryDTO;
import com.example.finance.Entity.Category;
import com.example.finance.Entity.User;
import com.example.finance.Repository.CategoryRepository;

@Service
public class CategoryService {

    @Autowired
    private final CategoryRepository categoryRepository;
    

    public CategoryService(CategoryRepository categoryRepository){
        this.categoryRepository = categoryRepository;
    }


    public CategoryDTO createCategory(String name, User user){
        Optional<Category> optionalCategory = categoryRepository.findByNameAndUser(name, user);
        if(optionalCategory.isPresent()){
            return optionalCategory.get().getDTO();
        }

        Category category = new Category();
        category.setName(name);
        category.setUser(user);
        categoryRepository.save(category);
        
        return category.getDTO();
    }




    public List<CategoryDTO> getAllCategories(User user){
        List<Category> categoryList = categoryRepository.findByUser(user);
        List<CategoryDTO> dtoList = categoryList.stream().map(Category::getDTO).collect(Collectors.toList());
        return dtoList;
    }






}
