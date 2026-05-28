package com.example.cashbackapp.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

// ГЛОБАЛЬНЫЙ ОБРАБОТЧИК ОШИБОК ВАЛИДАЦИИ
// Этот класс перехватывает исключения, возникающие в любом контроллере,
// и преобразует их в понятный JSON-ответ для фронтенда
// Без этого обработчика Spring возвращал бы стандартные сообщения об ошибках,
// которые неудобно парсить на фронте

@RestControllerAdvice
public class ValidationExceptionHandler {

    // ОБРАБОТКА ОШИБОК ВАЛИДАЦИИ (аннотации @Valid, @NotNull, @Min, @Max и т.д.)
    // Вызывается при отправке данных, которые не прошли валидацию
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // Лог в консоль для отладки
        System.out.println("=== VALIDATION ERROR ===");
        // Словарь для хранения ошибок: ключ — имя поля, значение — сообщение об ошибке
        Map<String, String> errors = new HashMap<>();

        // Перебираем все ошибки валидации
        ex.getBindingResult().getAllErrors().forEach(error -> {
            // Если ошибка относится к конкретному полю (например, percent)
            if (error instanceof FieldError) {
                // Название поля
                String fieldName = ((FieldError) error).getField();
                // Сообщение
                String errorMessage = error.getDefaultMessage();
                // Сохраняем в Map
                errors.put(fieldName, errorMessage);
                // Вывод в консоль
                System.out.println(fieldName + ": " + errorMessage);
            // Если ошибка глобальная
            } else {
                String errorMessage = error.getDefaultMessage();
                errors.put("validation", errorMessage);
                // Сохраняем под общим ключом "validation"
                System.out.println("Global: " + errorMessage);
            }
        });
        // Возвращаем ошибки с HTTP-статусом 400 (Bad Request)
        return ResponseEntity.badRequest().body(errors);
    }

    // ОБРАБОТКА ОШИБОК НЕЧИТАЕМЫХ ДАННЫХ
    // Вызывается, когда фронт отправил некорректный JSON
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleNotReadable(HttpMessageNotReadableException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("message", "Некорректные данные запроса");
        // Общее сообщение для пользователя
        error.put("detail", ex.getMostSpecificCause().getMessage());
        // Детали для разработчика
        return ResponseEntity.badRequest().body(error);
    }

    // ОБРАБОТКА ВСЕХ ОСТАЛЬНЫХ Runtime ОШИБОК
    // Вызывается при любой непредвиденной ошибке в коде
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntime(RuntimeException ex) {
        Map<String, String> error = new HashMap<>();
        error.put("message", ex.getMessage());
        // Сообщение из исключения (статус 500)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}