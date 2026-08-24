package com.protfolio.authservice.controller;

import com.protfolio.authservice.dto.AuthDTOs;
import com.protfolio.authservice.entity.User;
import com.protfolio.authservice.repository.UserRepository;
import com.protfolio.authservice.security.JwtUtil;
import com.protfolio.authservice.security.TokenBlacklistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;

    @PostMapping("/register")
    public ResponseEntity<AuthDTOs.AuthResponseDTO> register(@Valid @RequestBody AuthDTOs.RegisterRequestDTO request){
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalStateException("Username already taken");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role("ROLE_USER")
                .build();
        userRepository.save(user);

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new AuthDTOs.AuthResponseDTO(token, user.getUsername(), user.getRole()));

    }
    @PostMapping("/login")
    public ResponseEntity<AuthDTOs.AuthResponseDTO> login(@Valid @RequestBody AuthDTOs.LoginRequestDTO request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());
        return ResponseEntity.ok(new AuthDTOs.AuthResponseDTO(token, user.getUsername(), user.getRole()));
    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().build();
        }

        String token = authHeader.substring(7).trim();

        try {
            long remainingMs = jwtUtil.getRemainingValidityMs(token);
            tokenBlacklistService.blacklist(token, remainingMs);
        } catch (Exception ignored) {
            // Redis may be unavailable-do not fail the logout request.
        }

        return ResponseEntity.noContent().build();
    }


}
