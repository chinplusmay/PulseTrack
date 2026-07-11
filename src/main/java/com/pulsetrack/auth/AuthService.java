package com.pulsetrack.auth;
import com.pulsetrack.auth.dto.AuthResponse;
import com.pulsetrack.auth.dto.LoginRequest;
import com.pulsetrack.auth.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
