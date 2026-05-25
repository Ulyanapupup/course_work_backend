package com.example.cashbackapp.security.user;

import com.example.cashbackapp.model.User;
import com.example.cashbackapp.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class SecurityUserDetailsService implements UserDetailsService {

    private UserRepository repository;

    protected User findUserByUsername(String username) {
        return repository.findByUsername(username)
                .orElse(null);  // ВЕРНУТЬ null, А НЕ new User()
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = findUserByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("Пользователь не найден: " + username);
        }
        return new SecurityUser(user);
    }
}