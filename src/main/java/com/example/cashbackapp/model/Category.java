package com.example.cashbackapp.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //@NotBlank(message = "Название категории обязательно")
    private String name;

    //@NotNull(message = "Тип категории обязателен")
    @Enumerated(EnumType.STRING)
    private CategoryType type;

    @Column
    private String image;
}
