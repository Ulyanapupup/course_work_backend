package com.example.cashbackapp.security.jwt;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

// ОБРАБОТЧИК ОШИБКИ 403 (FORBIDDEN - ДОСТУП ЗАПРЕЩЁН)
// В моем проекте эта ошибка маловероятна, потому что используется только роль USER

@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    // Метод вызывается Spring Security, когда доступ запрещён
    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        // Устанавливаем тип содержимого ответа (JSON в кодировке UTF-8)
        response.setContentType("application/json; charset=UTF-8");
        // Устанавливаем HTTP-статус 403 FORBIDDEN (доступ запрещён)
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        // Записываем в тело ответа JSON с сообщением об ошибке
        // Фронтенд получит этот JSON и покажет пользователю
        response.getWriter().write("{\"message\": \"У вас недостаточно прав\"}");
    }
}