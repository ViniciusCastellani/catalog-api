package io.github.ViniciusCastellani.catalog_api.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserRegisterDTO {
    @NotBlank(message = "O nome é obrigatório")
    private String name;

    @Email(message = "Insira um email válido")
    @NotBlank(message = "O email é obrigatório")
    private String email;

    @NotBlank(message = "A senha é obrigatória")
    private String password;

    @NotBlank(message = "O confirmar senha é obrigatória")
    private String confirmPassword;
}
