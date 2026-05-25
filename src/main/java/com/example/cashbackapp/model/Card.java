package com.example.cashbackapp.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название карты обязательно")
    private String name;

    @JsonManagedReference
    @OneToMany(mappedBy = "card", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<Cashback> cashbacks = new ArrayList<>();

    // НОВОЕ ПОЛЕ: связь с пользователем
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
