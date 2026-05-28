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

    // Пояснение для активного особого кешбэка или для баллов
    // @Column(length = 1000) - в БД поле типа VARCHAR(1000) (для длинного текста)
    @Column(length = 1000)
    private String conditionDesc;

    //Совет о будущем выгодном особом кешбэке
    // @Column(length = 1000) - в БД поле типа VARCHAR(1000)
    @Column(length = 1000)
    private String futureSpecialAdvice;
}