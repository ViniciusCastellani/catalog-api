package io.github.ViniciusCastellani.catalog_api.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ResetPasswordDTO {
    @NotBlank(message = "O token é obrigatório")
    private String token;

    @NotBlank(message = "A nova senha é obrigatória")
    private String newPassword;

    @NotBlank(message = "A confirmação da senha é obrigatória")
    private String confirmNewPassword;
}
