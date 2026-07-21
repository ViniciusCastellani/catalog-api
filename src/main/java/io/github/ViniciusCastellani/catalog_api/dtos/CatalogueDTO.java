package io.github.ViniciusCastellani.catalog_api.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CatalogueDTO {
    @NotBlank(message = "O título é obrigatório")
    private String title;

    private PageSettingsDTO pageSettings;
    private String templateId;
    private String coverImageUrl;
}