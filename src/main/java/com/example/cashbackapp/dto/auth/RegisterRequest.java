package com.example.cashbackapp.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

@Data
public class RegisterRequest {

    @NotBlank(message = "Имя пользователя должно быть указано")
    private String username;

    @NotBlank(message = "Пароль должен быть указан")
    @Length(min = 5, message = "Длина пароля должна быть от 5 символов")
    private String password;
}