package com.example.cashbackapp.security.user;

import com.example.cashbackapp.model.User;
import com.example.cashbackapp.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

// СЕРВИС ДЛЯ ЗАГРУЗКИ ПОЛЬЗОВАТЕЛЯ ПО ИМЕНИ (ДЛЯ SPRING SECURITY)

// Этот сервис — связующее звено между Spring Security и моей БД
// Spring Security вызывает его каждый раз, когда нужно найти пользователя,
// Также используется в JwtAuthFilter для загрузки пользователя по имени из токена

@Service
@AllArgsConstructor
public class SecurityUserDetailsService implements UserDetailsService {

    private UserRepository repository;

    // Вспомогательный метод: найти пользователя по имени
    // Возвращает null, если не найден (а НЕ выбрасывает исключение)
    protected User findUserByUsername(String username) {
        return repository.findByUsername(username)
                .orElse(null); // Если не нашли — возвращаем null
    }

    // ГЛАВНЫЙ МЕТОД, КОТОРЫЙ ТРЕБУЕТ SPRING SECURITY
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Ищем пользователя в БД
        User user = findUserByUsername(username);
        // Если пользователь не найден — бросаем исключение
        // Spring Security поймает его и вернёт ошибку 401
        if (user == null) {
            throw new UsernameNotFoundException("Пользователь не найден: " + username);
        }
        // Оборачиваем нашу сущность User в SecurityUser (адаптер для Spring Security)
        // Теперь Spring Security знает о нашем пользователе
        return new SecurityUser(user);
    }
}