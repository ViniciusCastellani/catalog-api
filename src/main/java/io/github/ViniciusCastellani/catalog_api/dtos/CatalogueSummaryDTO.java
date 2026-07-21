package io.github.ViniciusCastellani.catalog_api.dtos;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CatalogueSummaryDTO {
    private String id;
    private String title;
    private boolean isTemplate;
    private String coverImageUrl;
    private LocalDateTime updatedAt;
    private LocalDateTime createdAt;
}

