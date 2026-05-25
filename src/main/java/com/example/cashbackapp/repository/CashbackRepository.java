package com.example.cashbackapp.repository;

import com.example.cashbackapp.model.Cashback;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CashbackRepository extends JpaRepository<Cashback, Long> {
}
