package io.github.ViniciusCastellani.catalog_api.dtos;

import io.github.ViniciusCastellani.catalog_api.models.CatalogueElement;
import io.github.ViniciusCastellani.catalog_api.models.PageSettings;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
public class CatalogueResponseDTO {
    private String id;
    private String title;
    private boolean isTemplate;
    private String coverImageUrl;
    private LocalDateTime updatedAt;
    private LocalDateTime createdAt;
    private PageSettings pageSettings;
    private Map<String, CatalogueElement> catalogElements;
}
