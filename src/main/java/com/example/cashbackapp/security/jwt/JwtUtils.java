package com.example.cashbackapp.security.jwt;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

// УТИЛИТНЫЙ КЛАСС ДЛЯ РАБОТЫ С JWT-ТОКЕНАМИ
// JWT (JSON Web Token) — это строковый токен, который содержит:
// Информацию о пользователе (имя, роль)
// Время создания и время истечения
// Цифровую подпись (чтобы нельзя было подделать)

// Структура токена: заголовок.полезная_нагрузка.подпись

@Component
public class JwtUtils {

    // Берём значения из application.properties
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private String expiresAt;

    private SecretKey key; // Ключ для подписи (создаётся из строки secret)
    private Date expiration; // Дата и время, когда токен истечёт

    // ИНИЦИАЛИЗАЦИЯ (выполняется один раз после создания бина)
    // @PostConstruct — аннотация, которая говорит Spring:
    // "Выполни этот метод сразу после того, как создашь объект класса"
    @PostConstruct
    public void init() {
        // Превращаем строку секрета в байты и создаём ключ для HMAC-SHA256
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        // Вычисляем дату истечения: текущее время + (expiresAt секунд * 1000 миллисекунд)
        this.expiration = new Date(System.currentTimeMillis() + 1000L * Long.parseLong(expiresAt));
    }

    // ГЕНЕРАЦИЯ JWT-ТОКЕНА
    // Вызывается при успешном входе пользователя (в AuthController)
    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                // setSubject — имя пользователя (sub в токене)
                .setSubject(userDetails.getUsername())
                // claim — добавляем дополнительную информацию (роль пользователя)
                .claim("role", userDetails.getAuthorities().iterator().next().getAuthority())
                // setIssuedAt — время создания токена
                .setIssuedAt(new Date())
                // setExpiration — время истечения токена (через 24 часа)
                .setExpiration(expiration)
                // signWith — подписываем токен секретным ключом (чтобы нельзя было подделать)
                .signWith(key, SignatureAlgorithm.HS256)
                // compact — собираем всё в одну строку
                .compact();
    }

    // ИЗВЛЕЧЬ ИМЯ ПОЛЬЗОВАТЕЛЯ ИЗ ТОКЕНА
    // Парсит токен и достаёт поле subject (которое содержит имя пользователя)
    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key) // Указываем ключ для проверки подписи
                .build() // Строим парсер
                .parseClaimsJws(token) // Парсим токен
                .getBody()  // Получаем полезную нагрузку (claims)
                .getSubject(); // Извлекаем поле subject (имя пользователя)
    }

    // ПРОВЕРИТЬ ВАЛИДНОСТЬ ТОКЕНА
    // Сравнивает имя пользователя из токена с именем из UserDetails.
    // Если имена совпадают и токен не просрочен/не подделан — true
    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            // Извлекаем имя из токена
            String username = extractUsername(token);
            // Проверяем, совпадает ли имя из токена с именем пользователя
            // (подпись и срок действия уже проверены внутри extractUsername)
            return username.equals(userDetails.getUsername());
        } catch (JwtException e) {
            // Если токен просрочен, подделан или испорчен — возвращаем false
            return false;
        }
    }
}