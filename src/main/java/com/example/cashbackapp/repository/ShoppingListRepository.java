package com.example.cashbackapp.repository;

import com.example.cashbackapp.model.ShoppingList;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShoppingListRepository extends JpaRepository<ShoppingList, Long>{
    List<ShoppingList> findByUserId(Long userId);
}
