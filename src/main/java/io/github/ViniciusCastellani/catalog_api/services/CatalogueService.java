package io.github.ViniciusCastellani.catalog_api.services;

import io.github.ViniciusCastellani.catalog_api.dtos.CatalogueDTO;
import io.github.ViniciusCastellani.catalog_api.dtos.CatalogueElementDTO;
import io.github.ViniciusCastellani.catalog_api.dtos.CatalogueResponseDTO;
import io.github.ViniciusCastellani.catalog_api.dtos.CatalogueSummaryDTO;
import io.github.ViniciusCastellani.catalog_api.models.Catalogue;
import io.github.ViniciusCastellani.catalog_api.models.CatalogueElement;
import io.github.ViniciusCastellani.catalog_api.models.PageSettings;
import io.github.ViniciusCastellani.catalog_api.repositories.CatalogueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;

import static java.util.UUID.randomUUID;

@Service
public class CatalogueService {
    @Autowired
    private CatalogueRepository catalogueRepository;

    @Autowired
    private SupabaseStorageService storageService;

    public Catalogue findById(String id) {
        return catalogueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Catálogo não encontrado"));
    }

    public Catalogue createCatalogue(CatalogueDTO dto, String userId) {
        Catalogue catalogue = new Catalogue();
        catalogue.setTitle(dto.getTitle());
        catalogue.setUserId(userId);
        catalogue.setTemplate(false);
        catalogue.setUpdatedAt(LocalDateTime.now());
        catalogue.setCoverImageUrl(dto.getCoverImageUrl());

        if (dto.getTemplateId() != null && !dto.getTemplateId().isBlank()) {
            // Usa findById para buscar o template
            Catalogue template = findById(dto.getTemplateId());

            PageSettings templateSettings = template.getPageSettings();
            PageSettings newSettings = new PageSettings();
            if (templateSettings != null) {
                String color = (templateSettings.getBackgroundColor() != null)
                        ? templateSettings.getBackgroundColor()
                        : "#FFFFFF";

                String imageUrl = (templateSettings.getBackgroundImageUrl() != null)
                        ? templateSettings.getBackgroundImageUrl()
                        : "";

                newSettings.setWidth(templateSettings.getWidth());
                newSettings.setHeight(templateSettings.getHeight());
                newSettings.setBackgroundColor(color);
                newSettings.setBackgroundImageUrl(imageUrl);
            }
            catalogue.setPageSettings(newSettings);
            catalogue.setCatalogElements(new HashMap<>(template.getCatalogElements()));
        } else if (dto.getPageSettings() != null) {
            PageSettings pageSettings = new PageSettings();
            pageSettings.setWidth(dto.getPageSettings().getWidth());
            pageSettings.setHeight(dto.getPageSettings().getHeight());
            pageSettings.setBackgroundColor(dto.getPageSettings().getBackgroundColor());
            pageSettings.setBackgroundImageUrl(dto.getPageSettings().getBackgroundImageUrl());

            catalogue.setPageSettings(pageSettings);
            catalogue.setCatalogElements(new HashMap<>());
        } else {
            throw new IllegalArgumentException("Informe as configurações da página ou o ID de um template válido.");
        }
        return catalogueRepository.save(catalogue);
    }

    public Catalogue updateCatalogue(String id, CatalogueDTO dto) {
        Catalogue catalogue = findById(id);

        if (dto.getTitle() != null && !dto.getTitle().isBlank()) {
            catalogue.setTitle(dto.getTitle());
        }

        if (dto.getPageSettings() != null) {
            PageSettings currentSettings = catalogue.getPageSettings();

            if (currentSettings == null) {
                currentSettings = new PageSettings();
            }

            if (dto.getPageSettings().getWidth() != null) {
                currentSettings.setWidth(dto.getPageSettings().getWidth());
            }

            if (dto.getPageSettings().getHeight() != null) {
                currentSettings.setHeight(dto.getPageSettings().getHeight());
            }

            if (dto.getPageSettings().getBackgroundColor() != null) {
                currentSettings.setBackgroundColor(dto.getPageSettings().getBackgroundColor());
            }

            if (dto.getPageSettings().getBackgroundImageUrl() != null) {
                String oldUrl = currentSettings.getBackgroundImageUrl();
                String newUrl = dto.getPageSettings().getBackgroundImageUrl();

                if (oldUrl != null && !oldUrl.isBlank() && !oldUrl.equals(newUrl)) {
                    storageService.deleteFileByUrl(oldUrl); 
                }

                currentSettings.setBackgroundImageUrl(newUrl);
            }

            catalogue.setPageSettings(currentSettings);
        }
        return catalogueRepository.save(catalogue);
    }

    public Catalogue saveElement(String catalogueId, CatalogueElementDTO elementDTO) {
        Catalogue catalogue = findById(catalogueId);

        CatalogueElement element = new CatalogueElement();
        String elementId = randomUUID().toString();

        element.setId(elementId);
        element.setType(elementDTO.getType());
        element.setContent(elementDTO.getContent());
        element.setPosX(elementDTO.getPosX());
        element.setPosY(elementDTO.getPosY());
        element.setWidth(elementDTO.getWidth());
        element.setHeight(elementDTO.getHeight());
        element.setTextColor(elementDTO.getTextColor() != null ? elementDTO.getTextColor() : "#FFFFFF");
        element.setFontFamily(elementDTO.getFontFamily() != null ? elementDTO.getFontFamily() : "serif");
        element.setFontSize(elementDTO.getFontSize() != null ? elementDTO.getFontSize() : 16);
        element.setTextStrokeColor(elementDTO.getTextStrokeColor());
        element.setTextStrokeWidth(elementDTO.getTextStrokeWidth() != null ? elementDTO.getTextStrokeWidth() : 0.0);

        catalogue.addElement(element);

        return catalogueRepository.save(catalogue);
    }

    public Catalogue updateElement(String catalogueId, String elementId, CatalogueElementDTO elementDTO) {
        Catalogue catalogue = findById(catalogueId);

        if (!catalogue.getCatalogElements().containsKey(elementId)) {
            throw new IllegalArgumentException("Elemento não encontrado neste catálogo!");
        }

        CatalogueElement element = catalogue.getCatalogElements().get(elementId);

        if ("IMAGE".equalsIgnoreCase(element.getType())
                && element.getContent() != null
                && !element.getContent().equals(elementDTO.getContent())) {
            storageService.deleteFileByUrl(element.getContent());
        }

        element.setType(elementDTO.getType());
        element.setContent(elementDTO.getContent());
        element.setPosX(elementDTO.getPosX());
        element.setPosY(elementDTO.getPosY());
        element.setWidth(elementDTO.getWidth());
        element.setHeight(elementDTO.getHeight());
        element.setTextColor(elementDTO.getTextColor() != null ? elementDTO.getTextColor() : "#FFFFFF");
        element.setFontFamily(elementDTO.getFontFamily() != null ? elementDTO.getFontFamily() : "serif");
        element.setFontSize(elementDTO.getFontSize() != null ? elementDTO.getFontSize() : 16);
        element.setTextStrokeColor(elementDTO.getTextStrokeColor());
        element.setTextStrokeWidth(elementDTO.getTextStrokeWidth() != null ? elementDTO.getTextStrokeWidth() : 0.0);

        catalogue.addElement(element);
        catalogue.setUpdatedAt(LocalDateTime.now());

        return catalogueRepository.save(catalogue);
    }

    public Catalogue removeElement(String catalogueId, String elementId) {
        Catalogue catalogue = findById(catalogueId);

        CatalogueElement element = catalogue.getCatalogElements().get(elementId);
        if (element == null) {
            throw new IllegalArgumentException("Elemento não encontrado para remoção!");
        }

        // Se for uma imagem/mídia que armazena a URL no 'content', apaga do Supabase
        if ("IMAGE".equalsIgnoreCase(element.getType()) && element.getContent() != null) {
            storageService.deleteFileByUrl(element.getContent());
        }

        catalogue.removeElement(elementId);
        catalogue.setUpdatedAt(LocalDateTime.now());
        return catalogueRepository.save(catalogue);
    }

    public List<Catalogue> findByUserId(String userId) {
        return catalogueRepository.findByUserId(userId);
    }

    public void deleteCatalogue(String catalogueId) {
        Catalogue catalogue = findById(catalogueId);

        // 1. Limpa a imagem de fundo das configurações de página, se houver
        if (catalogue.getPageSettings() != null && catalogue.getPageSettings().getBackgroundImageUrl() != null) {
            storageService.deleteFileByUrl(catalogue.getPageSettings().getBackgroundImageUrl());
        }

        // 2. Limpa a imagem da capa do catálogo, se houver
        if (catalogue.getCoverImageUrl() != null) {
            storageService.deleteFileByUrl(catalogue.getCoverImageUrl());
        }

        // 3. Limpa todas as imagens contidas nos elementos do catálogo
        if (catalogue.getCatalogElements() != null) {
            catalogue.getCatalogElements().values().stream()
                    .filter(elem -> "IMAGE".equalsIgnoreCase(elem.getType()) && elem.getContent() != null)
                    .forEach(elem -> storageService.deleteFileByUrl(elem.getContent()));
        }

        catalogueRepository.delete(catalogue);
    }

    public CatalogueSummaryDTO toSummaryDTO(Catalogue catalogue) {
        CatalogueSummaryDTO dto = new CatalogueSummaryDTO();
        dto.setId(catalogue.getId());
        dto.setTitle(catalogue.getTitle());
        dto.setTemplate(catalogue.isTemplate());
        dto.setCoverImageUrl(catalogue.getCoverImageUrl());
        dto.setCreatedAt(catalogue.getCreatedAt());
        dto.setUpdatedAt(catalogue.getUpdatedAt());
        return dto;
    }

    public CatalogueResponseDTO toResponseDTO(Catalogue catalogue) {
        CatalogueResponseDTO dto = new CatalogueResponseDTO();
        dto.setId(catalogue.getId());
        dto.setTitle(catalogue.getTitle());
        dto.setTemplate(catalogue.isTemplate());
        dto.setCoverImageUrl(catalogue.getCoverImageUrl());
        dto.setCreatedAt(catalogue.getCreatedAt());
        dto.setUpdatedAt(catalogue.getUpdatedAt());
        dto.setPageSettings(catalogue.getPageSettings());
        dto.setCatalogElements(catalogue.getCatalogElements());
        return dto;
    }
}