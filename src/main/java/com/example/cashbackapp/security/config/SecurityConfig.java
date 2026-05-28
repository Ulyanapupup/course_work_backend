package com.example.cashbackapp.security.config;

import com.example.cashbackapp.security.jwt.JwtAccessDeniedHandler;
import com.example.cashbackapp.security.jwt.JwtAuthFilter;
import com.example.cashbackapp.security.jwt.JwtAuthenticationEntryPoint;
import com.example.cashbackapp.security.user.SecurityUserDetailsService;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

// ГЛАВНЫЙ ФАЙЛ НАСТРОЙКИ БЕЗОПАСНОСТИ
// Это сердце Spring Security в проекте. Здесь настраивается:
// Какие URL-адреса доступны всем, а какие требуют авторизации
// JWT-аутентификация (проверка токенов)
// Обработка ошибок (401, 403)
// Шифрование паролей
// Отключение сессий (приложение stateless)

@Configuration
@EnableWebSecurity // Включает Spring Security
@EnableMethodSecurity // Включает защиту методов через аннотации (@PreAuthorize, @PostAuthorize и т.д.)
@AllArgsConstructor
public class SecurityConfig {

    // Сервис для загрузки пользователя по имени
    private SecurityUserDetailsService userDetailsService;
    // Фильтр, который перехватывает запросы и проверяет JWT-токен
    private JwtAuthFilter jwtAuthFilter;
    // Обработчик ошибки 401 (не авторизован) — токен отсутствует или недействителен
    private JwtAuthenticationEntryPoint unauthorizedHandler;
    // Обработчик ошибки 403 (доступ запрещён) — пользователь залогинен, но прав недостаточно
    private JwtAccessDeniedHandler accessDeniedHandler;
    // Настройки CORS (разрешаем запросы с фронтенда)
    private CorsConfigurationSource corsConfigurationSource;

    // ГЛАВНАЯ НАСТРОЙКА БЕЗОПАСНОСТИ
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // 1. ОТКЛЮЧЕНИЕ CSRF
                // CSRF (Cross-Site Request Forgery) — атака, когда злоумышленник подделывает запрос
                .csrf(AbstractHttpConfigurer::disable)
                // 2. НАСТРОЙКА CORS
                // Разрешаем запросы с фронтенда (порт 5173)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                // 3. УПРАВЛЕНИЕ СЕССИЯМИ
                // STATELESS — сервер не хранит сессии, каждый запрос проверяется по JWT-токену
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                // 4. НАСТРОЙКА ДОСТУПА К URL-АДРЕСАМ
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated()
                )
                // 5. ОБРАБОТКА ИСКЛЮЧЕНИЙ
                .exceptionHandling(handling ->
                        // 401 - не авторизован (нет токена или токен недействителен)
                        handling.authenticationEntryPoint(unauthorizedHandler)
                                // 403 - доступ запрещён (есть токен, но прав недостаточно)
                                .accessDeniedHandler(accessDeniedHandler)
                )
                // 6. ДОБАВЛЕНИЕ JWT-ФИЛЬТРА
                // Добавляем наш фильтр jwtAuthFilter ПЕРЕД стандартным UsernamePasswordAuthenticationFilter
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build(); // Собираем конфигурацию
    }

    // ПРОВАЙДЕР АУТЕНТИФИКАЦИИ
    // Этот объект говорит Spring Security:
    // Как искать пользователя в БД (через userDetailsService)
    // Как проверять пароль (через passwordEncoder)
    // Используется при логине для проверки введённого логина и пароля
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        // Указываем, где искать пользователя по имени
        provider.setUserDetailsService(userDetailsService);
        // Указываем, как проверять пароль (BCrypt — сравнивает хеш введённого пароля с хешем в БД)
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // МЕНЕДЖЕР АУТЕНТИФИКАЦИИ
    // Это главный объект, который управляет процессом входа.
    // Используется в AuthController.login() для проверки логина и пароля.
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        // Spring сам предоставляет настройки, мы их просто возвращаем
        return configuration.getAuthenticationManager();
    }

    // КОДИРОВЩИК ПАРОЛЕЙ
    // BCrypt — алгоритм хеширования паролей с солью.
    // Особенности:
    // Одностороннее шифрование (нельзя восстановить пароль из хеша)
    // Соль (случайные данные) делает хеш уникальным даже для одинаковых паролей

    // Используется:
    // При регистрации: passwordEncoder.encode(пароль) — шифрует пароль перед сохранением
    // При входе: passwordEncoder.matches(введённый, хеш) — сверяет пароль
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ОБРАБОТЧИК ВЫРАЖЕНИЙ ДЛЯ МЕТОДОВ
    // Используется для аннотаций @PreAuthorize, @PostAuthorize, @PreFilter, @PostFilter
    @Bean
    public MethodSecurityExpressionHandler methodSecurityExpressionHandler() {
        DefaultMethodSecurityExpressionHandler handler = new DefaultMethodSecurityExpressionHandler();
        return handler;
    }
}