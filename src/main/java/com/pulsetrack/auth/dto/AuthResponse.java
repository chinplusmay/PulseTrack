package com.pulsetrack.auth.dto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Response containing JWT token and user details")
public class AuthResponse {
    @Schema(description = "JWT Bearer Token used for authenticating subsequent requests", example = "eyJhbGciOiJIUzI1NiIsInR...")
    private String token;
    
    @Schema(description = "Authenticated user's email", example = "test@example.com")
    private String email;
    
    @Schema(description = "Assigned role of the user", example = "ROLE_USER")
    private String role;
}
