package com.example.cashbackapp.security.jwt;

import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// ЧЁРНЫЙ СПИСОК JWT-ТОКЕНОВ
// JWT-токены не хранятся на сервере. Когда пользователь выходит,
// токен продолжает оставаться валидным до истечения срока действия.
// Чтобы заблокировать его немедленно, мы добавляем токен в чёрный список
@Component
public class JwtBlacklist {

    // Хранилище токенов в чёрном списке
    // Set — множество (не может содержать дубликатов)
    // ConcurrentHashMap.newKeySet() — потокобезопасная реализация Set
    private final Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();

    // Добавить токен в чёрный список
    // Вызывается при выходе пользователя из системы
    public void blacklist(String token) {
        blacklistedTokens.add(token);
    }

    // Проверить, находится ли токен в чёрном списке
    // Вызывается в JwtAuthFilter при каждом запросе
    public boolean isBlacklisted(String token) {
        return blacklistedTokens.contains(token);
    }
}