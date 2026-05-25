package com.example.cashbackapp.repository;

import com.example.cashbackapp.model.Category;
import com.example.cashbackapp.model.CategoryType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findByType(CategoryType type);
}
