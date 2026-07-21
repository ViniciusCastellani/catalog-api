package io.github.ViniciusCastellani.catalog_api.controllers;

import io.github.ViniciusCastellani.catalog_api.dtos.*;
import io.github.ViniciusCastellani.catalog_api.models.User;
import io.github.ViniciusCastellani.catalog_api.services.EmailService;
import io.github.ViniciusCastellani.catalog_api.services.TokenService;
import io.github.ViniciusCastellani.catalog_api.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private EmailService emailService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@RequestBody @Valid UserRegisterDTO dto) {
        User user = userService.registerUser(dto);

        UserResponseDTO response = new UserResponseDTO();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setEmailVerified(user.isEmailVerified());
        response.setProfilePictureUrl(user.getProfilePictureUrl());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody @Valid UserLoginDTO dto) {
        User user = userService.login(dto);
        String token = tokenService.generateToken(user);

        return ResponseEntity.ok(Map.of("token", token));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(@RequestBody @Valid UserForgotPasswordDTO dto) {
        String devToken = null;

        try {
            String token = userService.generatePasswordResetToken(dto.getEmail());
            emailService.sendPasswordResetEmail(dto.getEmail(), token);

            if (!emailService.isConfigured()) {
                devToken = token;
            }
        } catch (IllegalArgumentException ignored) {
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Se este e-mail estiver cadastrado, você receberá as instruções de recuperação.");
        if (devToken != null) {
            response.put("devToken", devToken);
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestBody @Valid ResetPasswordDTO dto) {
        if (!dto.getNewPassword().equals(dto.getConfirmNewPassword())) {
            throw new IllegalArgumentException("A nova senha e a confirmação não coincidem.");
        }

        userService.resetPassword(dto);
        return ResponseEntity.ok("Senha redefinida com sucesso!");
    }
}