package com.example.cashbackapp.security.user;

import com.example.cashbackapp.model.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

// АДАПТЕР (ОБЁРТКА) ДЛЯ ПОЛЬЗОВАТЕЛЯ

// Spring Security работает со своим интерфейсом UserDetails
// А у меня есть своя сущность User с полями id, username, password, role

// Этот класс "оборачивает" мою сущность User,
// превращая её в объект, понятный Spring Security.

@AllArgsConstructor
@NoArgsConstructor
public class SecurityUser implements UserDetails {

    @Getter
    private User user;

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    // Возвращает права доступа пользователя (роль)
    // В Spring Security роли должны иметь префикс "ROLE_"
    // Без этого префикса аннотации типа @PreAuthorize("hasRole('USER')") не сработают
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }

    // Не истёк ли срок действия аккаунта? (true — не истёк)
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    // Не заблокирован ли аккаунт? (true — не заблокирован)
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    // Не истёк ли срок действия учётных данных (пароля)? (true — не истёк)
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    // Активен ли аккаунт? (true — активен)
    @Override
    public boolean isEnabled() {
        return true;
    }
}