package org.example.task1.shared.security;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.example.task1.shared.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Token issuance — demo only, replace with real IdP in production")
public class AuthController {

    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;

    // Encoded at startup by YOUR encoder instance — always matches
    private final Map<String, String> users = new HashMap<>();

    private static final Map<String, Role> ROLES = Map.of(
            "user",  Role.USER,
            "admin", Role.GLOBAL_ADMIN
    );

    @PostConstruct
    public void init() {
        users.put("user",  passwordEncoder.encode("password"));
        users.put("admin", passwordEncoder.encode("password"));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and receive a JWT token")
    public ResponseEntity<ApiResponse<TokenResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        String encodedPw = users.get(request.getUsername());
        if (encodedPw == null || !passwordEncoder.matches(request.getPassword(), encodedPw)) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Invalid credentials"));
        }

        Role role = ROLES.get(request.getUsername());
        String token = jwtUtils.generateToken(request.getUsername(), role);
        return ResponseEntity.ok(ApiResponse.ok(new TokenResponse(token, role.name())));
    }

    @Data
    public static class LoginRequest {
        @NotBlank
        private String username;
        @NotBlank
        private String password;
    }

    @Data
    public static class TokenResponse {
        private final String token;
        private final String role;
    }
}