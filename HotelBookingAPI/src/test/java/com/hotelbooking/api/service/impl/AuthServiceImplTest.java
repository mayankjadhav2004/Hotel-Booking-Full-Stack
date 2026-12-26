package com.hotelbooking.api.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hotelbooking.api.dto.RegisterRequest;
import com.hotelbooking.api.entity.User;
import com.hotelbooking.api.enums.Role;
import com.hotelbooking.api.exception.ConflictException;
import com.hotelbooking.api.repository.UserRepository;
import com.hotelbooking.api.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {
    @Mock private UserRepository users;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;
    @InjectMocks private AuthServiceImpl service;

    @Test
    void rejectsDuplicateEmailRegistration() {
        RegisterRequest request = new RegisterRequest("Guest", "guest@example.com", "password123", null);
        when(users.existsByEmailIgnoreCase(request.email())).thenReturn(true);

        assertThrows(ConflictException.class, () -> service.register(request));

        verify(passwordEncoder, never()).encode(any());
        verify(users, never()).save(any(User.class));
    }

    @Test
    void registersAsUserWithEncodedPasswordAndReturnsToken() {
        RegisterRequest request = new RegisterRequest("Guest", "guest@example.com", "password123", null);
        when(users.existsByEmailIgnoreCase(request.email())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("bcrypt-hash");
        when(users.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(any())).thenReturn("signed-jwt");

        var response = service.register(request);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(users).save(saved.capture());
        assertEquals("bcrypt-hash", saved.getValue().getPassword());
        assertEquals(Role.USER, saved.getValue().getRole());
        assertEquals("signed-jwt", response.accessToken());
    }
}
