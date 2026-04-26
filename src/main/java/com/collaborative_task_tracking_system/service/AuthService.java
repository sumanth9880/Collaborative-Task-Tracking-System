package com.collaborative_task_tracking_system.service;

import com.collaborative_task_tracking_system.dto.auth.AuthResponse;
import com.collaborative_task_tracking_system.dto.auth.LoginRequest;
import com.collaborative_task_tracking_system.dto.auth.RegisterRequest;
import com.collaborative_task_tracking_system.entity.AppUser;
import com.collaborative_task_tracking_system.mapper.ResponseMapper;
import com.collaborative_task_tracking_system.dto.user.UserResponse;
import com.collaborative_task_tracking_system.repository.UserRepository;
import com.collaborative_task_tracking_system.security.AppUserPrincipal;
import com.collaborative_task_tracking_system.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final ResponseMapper mapper;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            ResponseMapper mapper
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.mapper = mapper;
    }

    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BadCredentialsException("Email already in use");
        }
        AppUser user = new AppUser();
        user.setFullName(request.fullName().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        AppUser savedUser = userRepository.save(user);
        return mapper.toUserResponse(savedUser);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password())
        );
        AppUser user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        String token = jwtService.generateToken(new AppUserPrincipal(user));
        return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds());
    }
}

