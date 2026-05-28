package com.example.cashbackapp.security.jwt;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

// ОБРАБОТЧИК ОШИБКИ 401 (UNAUTHORIZED - НЕ АВТОРИЗОВАН)
// Эта ошибка возникает, когда пользователь НЕ АВТОРИЗОВАН
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    // Метод вызывается Spring Security, когда запрос требует аутентификации,
    // но пользователь не авторизован
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        // Устанавливаем тип содержимого ответа (JSON в кодировке UTF-8)
        response.setContentType("application/json; charset=UTF-8");
        // Устанавливаем HTTP-статус 401 UNAUTHORIZED (не авторизован)
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        // Записываем в тело ответа JSON с сообщением об ошибке
        // Фронтенд получит этот JSON, интерсептор Axios поймает ошибку 401
        // и перенаправит пользователя на страницу логина
        response.getWriter().write("{\"message\": \"Вы не авторизованы в системе или токен недействителен\"}");
    }
}