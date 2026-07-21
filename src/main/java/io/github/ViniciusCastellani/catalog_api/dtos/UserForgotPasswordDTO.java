package io.github.ViniciusCastellani.catalog_api.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserForgotPasswordDTO {
    @Email(message = "Insira um email válido")
    @NotBlank(message = "O email é obrigatório")
    private String email;
}
