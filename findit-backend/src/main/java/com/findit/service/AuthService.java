package com.findit.service;

import com.findit.dto.Dtos.*;
import com.findit.model.User;
import com.findit.repository.UserRepository;
import com.findit.security.JwtService;
import com.findit.util.Errors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmail(email)) throw Errors.conflict("Email is already registered");
        User u = new User();
        u.setFullName(r.fullName().trim());
        u.setEmail(email);
        u.setPassword(encoder.encode(r.password()));
        u.setPhone(r.phone());
        users.save(u);
        return response(u);
    }

    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email().trim().toLowerCase())
                .orElseThrow(() -> Errors.unauthorized("Invalid email or password"));
        if (!encoder.matches(r.password(), u.getPassword())) throw Errors.unauthorized("Invalid email or password");
        return response(u);
    }

    private AuthResponse response(User u) {
        return new AuthResponse(jwt.generate(u.getEmail()), u.getId(), u.getFullName(), u.getEmail());
    }
}
