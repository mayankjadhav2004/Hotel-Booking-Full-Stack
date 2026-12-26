package com.hotelbooking.api.service.impl;

import com.hotelbooking.api.dto.AuthResponse;
import com.hotelbooking.api.dto.LoginRequest;
import com.hotelbooking.api.dto.RegisterRequest;
import com.hotelbooking.api.dto.UserResponse;
import com.hotelbooking.api.entity.User;
import com.hotelbooking.api.enums.Role;
import com.hotelbooking.api.exception.ConflictException;
import com.hotelbooking.api.exception.UnauthorizedException;
import com.hotelbooking.api.repository.UserRepository;
import com.hotelbooking.api.security.AppUserPrincipal;
import com.hotelbooking.api.security.JwtService;
import com.hotelbooking.api.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("An account with this email already exists");
        }
        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPhoneNumber(request.phoneNumber() == null ? null : request.phoneNumber().trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user = userRepository.save(user);
        return createResponse(new AppUserPrincipal(user), user);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        try {
            var authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
            AppUserPrincipal principal = (AppUserPrincipal) authentication.getPrincipal();
            User user = userRepository.findById(principal.getId())
                    .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
            return createResponse(principal, user);
        } catch (org.springframework.security.core.AuthenticationException exception) {
            throw new UnauthorizedException("Invalid email or password");
        }
    }

    private AuthResponse createResponse(AppUserPrincipal principal, User user) {
        return new AuthResponse(jwtService.generateToken(principal), "Bearer", JwtService.EXPIRATION_SECONDS,
                new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPhoneNumber(),
                        user.getRole(), user.getCreatedAt()));
    }
}
