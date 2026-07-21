package io.github.ViniciusCastellani.catalog_api.services;

import io.github.ViniciusCastellani.catalog_api.dtos.ResetPasswordDTO;
import io.github.ViniciusCastellani.catalog_api.dtos.UserLoginDTO;
import io.github.ViniciusCastellani.catalog_api.dtos.UserRegisterDTO;
import io.github.ViniciusCastellani.catalog_api.dtos.UserUpdatePasswordDTO;
import io.github.ViniciusCastellani.catalog_api.dtos.UserUpdateProfileDTO;
import io.github.ViniciusCastellani.catalog_api.models.User;
import io.github.ViniciusCastellani.catalog_api.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public User registerUser(UserRegisterDTO dto){
        if (userRepository.existsByEmail(dto.getEmail())){
            throw new IllegalArgumentException("Este e-mail já está cadastrado no sistema!");
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())){
            throw new IllegalArgumentException("A senha e a confirmação de senha não coincidem.");
        }

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        return userRepository.save(user);
    }

    public User findById(String id){
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
    }

    public User login(UserLoginDTO dto){
        User user = userRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("E-mail ou senha inválidos."));

        if (!passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())){
            throw new IllegalArgumentException("E-mail ou senha inválidos.");
        }

        if (!user.isActive()){
            throw new IllegalArgumentException("Esta conta foi desativada.");
        }

        return user;
    }

    public User findByEmail(String email){
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Nenhum usuário encontrado com este e-mail."));
    }

    public User updateProfile(String id, UserUpdateProfileDTO dto){
        User user = findById(id);

        if (dto.getName() != null && !dto.getName().isBlank()){
            user.setName(dto.getName());
        }

        user.setProfilePictureUrl(dto.getProfilePictureUrl());

        return userRepository.save(user);
    }

    public void updatePassword(String id, UserUpdatePasswordDTO dto){
        User user = findById(id);

        if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPasswordHash())){
            throw new IllegalArgumentException("A senha atual informada está incorreta");
        }

        if (!dto.getNewPassword().equals(dto.getConfirmNewPassword())){
            throw new IllegalArgumentException("A nova senha e a confirmação não coincidem.");
        }

        user.changePassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepository.save(user);
    }

    public String generatePasswordResetToken(String email){
        User user = findByEmail(email);

        String token =  UUID.randomUUID().toString();
        user.setPasswordResetToken(token);

        user.setPasswordResetExpiresAt(LocalDateTime.now().plusMinutes(15));

        userRepository.save(user);

        return token;
    }

    public void resetPassword(ResetPasswordDTO dto){
        if (!dto.getNewPassword().equals(dto.getConfirmNewPassword())){
            throw new IllegalArgumentException("A nova senha e a confirmação não coincidem.");
        }

        User user = userRepository.findByPasswordResetToken(dto.getToken())
                .orElseThrow(() -> new IllegalArgumentException("Token de recuperação inválido."));

        if (user.getPasswordResetExpiresAt().isBefore(LocalDateTime.now())){
            throw new IllegalArgumentException("Este token já expirou! Solicite uma nova recuperação");
        }

        user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));

        user.setPasswordResetExpiresAt(null);
        user.setPasswordResetToken(null);

        userRepository.save(user);
    }

    public void deleteUser(String id){
        User user = findById(id);
        user.deleteAccount();
        userRepository.save(user);
    }
}