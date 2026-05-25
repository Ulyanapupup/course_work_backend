package com.example.cashbackapp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String itemName;
    private String categoryName;
    private String cardName;
    private Double percent;

    @Column(length = 1000)
    private String conditionDesc;

    @Column(length = 1000)
    private String futureSpecialAdvice;  // НОВОЕ ПОЛЕ для 💡 советов
}