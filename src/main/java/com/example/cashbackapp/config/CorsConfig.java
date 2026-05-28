package com.example.cashbackapp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

// Конфигурация CORS (Cross-Origin Resource Sharing)
// CORS — это механизм безопасности браузера, который запрещает веб-страницам * отправлять запросы на другие домены/порты
// Браузер блокирует запросы с одного порта на другой
// Этот класс разрешает браузеру отправлять запросы с фронтенда на бэкенд

@Configuration
public class CorsConfig {

    // Spring автоматически подхватит бин и применит ко всем запросам
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Разрешённые источники (с каких адресов можно отправлять запросы)
        // Только с порта 5173 (фронтенд)
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        // Разрешённые HTTP-методы (типы запросов)
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // Разрешённые заголовки (все)
        config.setAllowedHeaders(List.of("*"));
        // Разрешить отправку куки и авторизационных данных (токенов)
        config.setAllowCredentials(true);

        // Создаём источник CORS-настроек
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // Применяем настройки ко всем URL-адресам (/** - означает все эндпоинты)
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}