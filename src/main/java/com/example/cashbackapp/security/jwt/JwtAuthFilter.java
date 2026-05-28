package com.example.cashbackapp.security.jwt;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// JWT-ФИЛЬТР (САМЫЙ ВАЖНЫЙ ФАЙЛ ДЛЯ АВТОРИЗАЦИИ)
// Этот фильтр перехватывает КАЖДЫЙ запрос к серверу и проверяет JWT-токен
// Если токен валидный — пропускает запрос дальше
// Если токена нет или он невалидный — запрос не пройдёт (если URL требует авторизации)

// Фильтр срабатывает для каждого HTTP-запроса (кроме тех, что исключены в SecurityConfig)

@Component
@AllArgsConstructor
// OncePerRequestFilter — гарантирует один вызов на запрос
public class JwtAuthFilter extends OncePerRequestFilter {

    private JwtUtils jwtUtils; // Утилитный класс для работы с JWT (генерация, проверка, извлечение)
    private JwtBlacklist jwtBlacklist; // Чёрный список токенов (при выходе)
    private UserDetailsService userDetailsService; // Сервис для загрузки пользователя из БД

    // Главный метод фильтра. Вызывается для каждого запроса.
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // Достаем токен из заголовка, типа Bearer rehgbferhfbae..."
        final String authHeader = request.getHeader("Authorization");
        final String token;
        final String username;

        // Если заголовка нет или он не начинается с "Bearer " — пропускаем запрос дальше
        // Spring Security потом сам решит, нужна ли авторизация для этого URL
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Извлекаем сам токен (без слова "Bearer ")
        // substring(7) — отрезаем первые 7 символов ("Bearer ")
        token = authHeader.substring(7);
        // Извлекаем имя пользователя из токена
        try {
            username = jwtUtils.extractUsername(token);
        } catch (JwtException e) {
            // Если токен невалидный (подделка, просрочен) — пропускаем запрос
            // Spring Security вернёт 401
            filterChain.doFilter(request, response);
            return;
        }

        // Проверка, находится ли токен в черном списке
        // Если пользователь вышел из системы, его токен здесь
        if (jwtBlacklist.isBlacklisted(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Если пользователь еще не авторизован
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // Загружаем пользователя из БД по имени
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            // Проверяем валидность токена (подпись + срок действия)
            if (jwtUtils.validateToken(token, userDetails)) {
                // Создаём объект аутентификации (пользователь, пароль (null), права доступа)
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                // Сохраняем объект аутентификации в SecurityContext
                // Теперь Spring Security знает, что пользователь авторизован
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        // Пропускаем запрос к следующему фильтру, в итоге он дойдет до контроллера
        filterChain.doFilter(request, response);
    }
}