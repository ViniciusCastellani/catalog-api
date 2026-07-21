package io.github.ViniciusCastellani.catalog_api.dtos;

import lombok.Data;

@Data
public class UserResponseDTO {
    private String id;
    private String name;
    private String email;
    private boolean isEmailVerified;
    private String profilePictureUrl;
}
