package com.example.cashbackapp.service;

import com.example.cashbackapp.dto.auth.RegisterRequest;
import com.example.cashbackapp.model.User;
import com.example.cashbackapp.model.UserRole;
import com.example.cashbackapp.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Вызывается из контроллера AuthController

@Service
@AllArgsConstructor
public class UserService {

    private UserRepository userRepository;
    // Кодировщик паролей (BCrypt) — используется для хеширования паролей при регистрации
    private PasswordEncoder passwordEncoder;

    public void registerUser(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            // Проверяем, существует ли пользователь с таким именем
            throw new RuntimeException("Имя пользователя уже занято");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        // Пароль нужно зашифровать, прежде чем сохранять в БД
        // BCrypt — это алгоритм хеширования с солью (невозможно восстановить исходный пароль)
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.USER);

        userRepository.save(user);
    }

    // Получить пользователя по имени
    public User getCurrentUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
    }

    // Получить пользователя по ID
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
    }
}