package com.example.cashbackapp.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShoppingList {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Название списка обязательно")
    private String name;

    private LocalDate purchaseDate; // Дата, когда планируется покупка

    // Связь с товарами в списке
    // JsonManagedReference - управляемая сторона при JSON-сериализации
    // mappedBy = "shoppingList" - поле в классе Item, которое ссылается на этот список
    // cascade = CascadeType.ALL - при сохранении/удалении списка, товары тоже сохраняются/удаляются
    // orphanRemoval = true - если товар удалён из списка, он удаляется из БД
    @JsonManagedReference
    @OneToMany(mappedBy = "shoppingList", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Item> items = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
