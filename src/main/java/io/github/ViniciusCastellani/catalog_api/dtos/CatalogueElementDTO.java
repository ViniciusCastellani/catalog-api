package io.github.ViniciusCastellani.catalog_api.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CatalogueElementDTO {
    @NotBlank(message = "O tipo do elemento é obrigatório")
    private String type;

    private String content;

    @Min(value = 0, message = "A posição X não pode ser negativa")
    private int posX;

    @Min(value = 0, message = "A posição Y não pode ser negativa")
    private int posY;

    @Min(value = 1, message = "A largura do elemento deve ser maior que zero")
    private int width;

    @Min(value = 1, message = "A altura do elemento deve ser maior que zero")
    private int height;

    private String textColor;

    private String fontFamily;

    private Integer fontSize;

    private String textStrokeColor;

    private Double textStrokeWidth;
}