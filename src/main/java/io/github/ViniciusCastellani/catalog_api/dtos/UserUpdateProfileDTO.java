package io.github.ViniciusCastellani.catalog_api.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserUpdateProfileDTO {
    @NotBlank(message = "O nome é obrigatório")
    private String name;

    private String profilePictureUrl;
}
