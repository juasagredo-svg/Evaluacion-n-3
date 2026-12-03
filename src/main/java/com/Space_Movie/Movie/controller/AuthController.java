package com.Space_Movie.Movie.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Space_Movie.Movie.DTO.AuthResponseDTO;
import com.Space_Movie.Movie.DTO.LoginDTO;
import com.Space_Movie.Movie.security.JwtService;
import com.Space_Movie.Movie.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Valid @RequestBody LoginDTO loginDTO) {
        return ResponseEntity.ok(authService.login(loginDTO));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(Authentication authentication) {
        UserDetails user = (UserDetails) authentication.getPrincipal();

        String token = jwtService.generarToken(user);

        String rol = user.getAuthorities().stream()
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .orElse("USUARIO");

        return ResponseEntity.ok(
                new AuthResponseDTO(token, user.getUsername(), rol));
    }
}
