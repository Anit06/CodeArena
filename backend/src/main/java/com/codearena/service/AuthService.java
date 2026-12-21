package com.codearena.service;

import com.codearena.dto.AuthenticationRequest;
import com.codearena.dto.AuthenticationResponse;
import com.codearena.dto.RegistrationRequest;
import com.codearena.dto.UserResponse;
import com.codearena.entity.User;
import com.codearena.entity.UserRole;
import com.codearena.exception.DuplicateResourceException;
import com.codearena.repository.UserRepository;
import com.codearena.security.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthenticationResponse register(RegistrationRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase(java.util.Locale.ROOT);
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateResourceException("Username is already in use");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email is already in use");
        }
        User user = new User(username, email, passwordEncoder.encode(request.password()), UserRole.USER);
        try {
            return response(userRepository.saveAndFlush(user));
        } catch (DataIntegrityViolationException exception) {
            throw new DuplicateResourceException("Username or email is already in use");
        }
    }

    @Transactional(readOnly = true)
    public AuthenticationResponse login(AuthenticationRequest request) {
        String email = request.email().trim().toLowerCase(java.util.Locale.ROOT);
        User user = userRepository.findByEmailIgnoreCase(email)
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        return response(user);
    }

    @Transactional(readOnly = true)
    public UserResponse currentUser(User user) {
        return UserResponse.from(user);
    }

    private AuthenticationResponse response(User user) {
        return new AuthenticationResponse(jwtService.generateToken(user), "Bearer",
                jwtService.getExpirationMs() / 1000, UserResponse.from(user));
    }
}
