package io.github.ViniciusCastellani.catalog_api.controllers;

import io.github.ViniciusCastellani.catalog_api.dtos.UserResponseDTO;
import io.github.ViniciusCastellani.catalog_api.dtos.UserUpdatePasswordDTO;
import io.github.ViniciusCastellani.catalog_api.dtos.UserUpdateProfileDTO;
import io.github.ViniciusCastellani.catalog_api.models.User;
import io.github.ViniciusCastellani.catalog_api.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    private User getAuthenticatedUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getCurrentUser() {
        User currentUser = getAuthenticatedUser();

        UserResponseDTO response = new UserResponseDTO();
        response.setId(currentUser.getId());
        response.setName(currentUser.getName());
        response.setEmail(currentUser.getEmail());
        response.setEmailVerified(currentUser.isEmailVerified());
        response.setProfilePictureUrl(currentUser.getProfilePictureUrl());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponseDTO> updateProfile(@RequestBody @Valid UserUpdateProfileDTO dto){
        User currentUser = getAuthenticatedUser();
        User updatedUser = userService.updateProfile(currentUser.getId(), dto);

        UserResponseDTO response = new UserResponseDTO();
        response.setId(updatedUser.getId());
        response.setName(updatedUser.getName());
        response.setEmail(updatedUser.getEmail());
        response.setEmailVerified(updatedUser.isEmailVerified());
        response.setProfilePictureUrl(updatedUser.getProfilePictureUrl());

        return ResponseEntity.ok(response);
    }

    @PutMapping("/update-password")
    public ResponseEntity<String> updatePassword(@RequestBody @Valid UserUpdatePasswordDTO dto){
        User currentUser = getAuthenticatedUser();
        userService.updatePassword(currentUser.getId(), dto);
        return ResponseEntity.ok("Senha atualizada com sucesso!");
    }

    @DeleteMapping("/delete-account")
    public ResponseEntity<String> deleteAccount(){
        User currentUser = getAuthenticatedUser();
        userService.deleteUser(currentUser.getId());
        return ResponseEntity.ok("Conta excluída com sucesso.");
    }
}
