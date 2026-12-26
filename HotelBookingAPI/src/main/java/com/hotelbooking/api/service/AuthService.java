package com.hotelbooking.api.service;

import com.hotelbooking.api.dto.AuthResponse;
import com.hotelbooking.api.dto.LoginRequest;
import com.hotelbooking.api.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
