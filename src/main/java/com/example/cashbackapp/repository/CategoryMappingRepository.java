package com.example.cashbackapp.repository;

import com.example.cashbackapp.model.CategoryMapping;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryMappingRepository extends JpaRepository<CategoryMapping, Long> {
    List<CategoryMapping> findByProductCategoryId(Long productCategoryId);
}
