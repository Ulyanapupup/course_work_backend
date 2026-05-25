package com.example.cashbackapp.controller;

import com.example.cashbackapp.model.Category;
import com.example.cashbackapp.model.CategoryType;
import com.example.cashbackapp.repository.CategoryRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "http://localhost:5173")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/cashback")
    public List<Category> getCashbackCategories() {
        return categoryRepository.findByType(CategoryType.CASHBACK);
    }

    @GetMapping("/product")
    public List<Category> getProductCategories() {
        return categoryRepository.findByType(CategoryType.PRODUCT);
    }
}
