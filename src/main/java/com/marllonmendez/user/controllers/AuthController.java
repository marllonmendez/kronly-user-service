package com.marllonmendez.user.controllers;

import com.marllonmendez.user.dtos.*;
import com.marllonmendez.user.entities.UserEntity;
import com.marllonmendez.user.repositories.UserRepository;
import com.marllonmendez.user.services.TokenService;
import com.marllonmendez.user.services.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<TokenResponseDTO> login(@RequestBody @Valid AuthDTO authDTO) {
        var userNamePassword = new UsernamePasswordAuthenticationToken(authDTO.email(), authDTO.password());
        var auth = this.authenticationManager.authenticate(userNamePassword);
        var user = (UserEntity) Objects.requireNonNull(auth.getPrincipal());
        var accessToken = this.tokenService.generateAccessToken(user);
        var refreshToken = this.tokenService.generateRefreshToken(user);

        return ResponseEntity.ok(new TokenResponseDTO(accessToken, refreshToken));
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponseDTO> refresh(@RequestBody @Valid RefreshTokenRequestDTO refreshTokenRequestDTO) {
        var email = this.tokenService.validateRefreshToken(refreshTokenRequestDTO.refreshToken());

        if (email.isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        var user = (UserEntity) this.userRepository.findByEmail(email);
        var newAccessToken = this.tokenService.generateRefreshToken(user);
        var newRefreshToken = this.tokenService.generateRefreshToken(user);

        return ResponseEntity.ok(new TokenResponseDTO(newAccessToken, newRefreshToken));
    }


    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@RequestBody @Valid UserRequestDTO userRequestDTO) {
        return ResponseEntity.ok(userService.createUser(userRequestDTO));
    }

}