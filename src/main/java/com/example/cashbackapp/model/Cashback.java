package com.example.cashbackapp.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cashback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Процент кешбэка обязателен")
    @Min(value = 0, message = "Процент не может быть отрицательным")
    @Max(value = 100, message = "Процент не может быть больше 100")
    private Double percent;

    // Связь с картой (владельцем кешбэка)
    // JsonBackReference - обратная сторона связи (чтобы не было зацикливания при JSON-сериализации)
    // JoinColumn(name = "card_id") - внешний ключ в таблице cashback, ссылающийся на card(id)
    // ToString.Exclude - исключаем из toString() (чтобы избежать зацикливания)
    @JsonBackReference
    @ManyToOne
    @JoinColumn(name = "card_id")
    @ToString.Exclude
    private Card card;

    @NotNull(message = "Категория обязательна")
    @ManyToOne(fetch = FetchType.EAGER)
    private Category category;

    @NotNull(message = "Тип кешбэка обязателен")
    @Enumerated(EnumType.STRING)
    private CashbackType type = CashbackType.REGULAR;

    // Для баллов: курс конвертации (1 балл = X рублей)
    // Валидация для типа POINTS
    // @AssertTrue - метод должен вернуть true, чтобы валидация прошла успешно
    @AssertTrue(message = "Для типа POINTS необходимо указать conversionRate")
    private boolean isValidConversionRate() {
        if (type == CashbackType.POINTS) {
            return conversionRate != null && conversionRate > 0;
        }
        return true; // Для других типов проверка не требуется
    }

    @Min(value = 1, message = "День недели должен быть от 1 до 7")
    @Max(value = 7, message = "День недели должен быть от 1 до 7")
    private Integer weekDay;

    // Валидация для типа SPECIAL
    // @AssertTrue - метод должен вернуть true, чтобы валидация прошла успешно
    // Проверяет: если тип SPECIAL, то должен быть указан либо weekDay, либо startDate
    @AssertTrue(message = "Для типа SPECIAL необходимо указать дату или день недели")
    private boolean isValidSpecial() {
        if (type == CashbackType.SPECIAL) {
            // Проверяем: указан ли день недели ИЛИ указана ли начальная дата
            return (weekDay != null && weekDay >= 1 && weekDay <= 7)
                    || startDate != null;
        }
        return true; // Для других типов проверка не требуется
    }

    private Double conversionRate;
    private LocalDate startDate;
    private LocalDate endDate;
}