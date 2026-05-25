package com.example.cashbackapp.controller;

import com.example.cashbackapp.dto.auth.AuthRequest;
import com.example.cashbackapp.dto.auth.AuthResponse;
import com.example.cashbackapp.dto.auth.RegisterRequest;
import com.example.cashbackapp.model.User;
import com.example.cashbackapp.security.jwt.JwtBlacklist;
import com.example.cashbackapp.security.jwt.JwtUtils;
import com.example.cashbackapp.security.user.SecurityUser;
import com.example.cashbackapp.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@AllArgsConstructor
public class AuthController {

    private UserService userService;
    private AuthenticationManager authenticationManager;
    private JwtUtils jwtUtils;
    private JwtBlacklist jwtBlacklist;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            SecurityUser userDetails = (SecurityUser) authentication.getPrincipal();
            String jwt = jwtUtils.generateToken(userDetails);

            return new ResponseEntity<>(new AuthResponse("Вы успешно вошли в систему", jwt), HttpStatus.OK);
        } catch (BadCredentialsException e) {
            return new ResponseEntity<>(new AuthResponse("Неверные учетные данные"), HttpStatus.UNAUTHORIZED);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            jwtBlacklist.blacklist(token);
        }
        return ResponseEntity.ok(new AuthResponse("Вы вышли из системы"));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            userService.registerUser(request);
            return ResponseEntity.ok(new AuthResponse("Регистрация успешна"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new AuthResponse(e.getMessage()));
        }
    }

    @GetMapping("/current-user")
    public User currentUser(@AuthenticationPrincipal SecurityUser securityUser) {
        return securityUser.getUser();
    }
}