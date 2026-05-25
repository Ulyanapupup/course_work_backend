package com.example.cashbackapp.repository;

import com.example.cashbackapp.model.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// мост к БД
public interface CardRepository extends JpaRepository<Card, Long> {
    List<Card> findByUserId(Long userId);
}
