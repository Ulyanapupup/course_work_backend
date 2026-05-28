package com.example.cashbackapp.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    // Связь с картами пользователя
    // mappedBy = "user" - поле в классе Card, которое ссылается на этого пользователя
    // cascade = CascadeType.ALL - при удалении пользователя удалятся и все его карты
    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Card> cards = new ArrayList<>();

    // Связь со списками покупок пользователя
    // mappedBy = "user" - поле в классе ShoppingList, которое ссылается на этого пользователя
    // cascade = CascadeType.ALL - при удалении пользователя удалятся и все его списки
    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<ShoppingList> shoppingLists = new ArrayList<>();

    // Связь с отчётами пользователя
    // mappedBy = "user" - поле в классе AnalyticsReport, которое ссылается на этого пользователя
    // cascade = CascadeType.ALL - при удалении пользователя удалятся и все его отчёты
    @JsonIgnore
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<AnalyticsReport> analyticsReports = new ArrayList<>();
}