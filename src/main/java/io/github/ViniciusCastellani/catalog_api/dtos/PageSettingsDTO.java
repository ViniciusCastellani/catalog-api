package io.github.ViniciusCastellani.catalog_api.dtos;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class PageSettingsDTO {
    @Min(value = 1, message = "A largura da página deve ser maior que zero")
    private Integer width;

    @Min(value = 1, message = "A altura da página deve ser maior que zero")
    private Integer height;

    private String backgroundImageUrl;
    private String backgroundColor;
}
