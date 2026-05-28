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

    // Связь с кешбэками
    // JsonManagedReference - управляемая сторона при JSON-сериализации (предотвращает зацикливание)
    // mappedBy = "card" - поле в классе Cashback, которое ссылается на эту карту
    // cascade = CascadeType.ALL - при сохранении/удалении карты, все связанные кешбэки тоже сохраняются/удаляются
    // orphanRemoval = true - если кешбэк удалён из списка, он удаляется и из БД
    // ToString.Exclude - исключаем это поле из метода toString() (чтобы избежать зацикливания)
    @JsonManagedReference
    @OneToMany(mappedBy = "card", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    // Список кешбэков этой карты
    private List<Cashback> cashbacks = new ArrayList<>();

    // Связь с пользователем (владельцем карты)
    // JoinColumn(name = "user_id") - внешний ключ в таблице card, ссылающийся на users(id)
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
