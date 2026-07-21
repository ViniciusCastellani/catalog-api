package io.github.ViniciusCastellani.catalog_api.controllers;

import io.github.ViniciusCastellani.catalog_api.dtos.*;
import io.github.ViniciusCastellani.catalog_api.models.Catalogue;
import io.github.ViniciusCastellani.catalog_api.models.CatalogueElement;
import io.github.ViniciusCastellani.catalog_api.models.User;
import io.github.ViniciusCastellani.catalog_api.services.CatalogueService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/catalogues")
public class CatalogueController {

    @Autowired
    private CatalogueService catalogueService;

    private User getAuthenticatedUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @PostMapping
    public ResponseEntity<Catalogue> create(@RequestBody @Valid CatalogueDTO dto) {
        User currentUser = getAuthenticatedUser();

        Catalogue catalogue = catalogueService.createCatalogue(dto, currentUser.getId());
        return ResponseEntity.ok(catalogue);
    }

    @GetMapping
    public ResponseEntity<List<CatalogueSummaryDTO>> listMyCatalogues() {
        User currentUser = getAuthenticatedUser();
        List<Catalogue> catalogues = catalogueService.findByUserId(currentUser.getId());

        List<CatalogueSummaryDTO> summaries = catalogues.stream()
                .map(catalogueService::toSummaryDTO)
                .toList();
        return ResponseEntity.ok(summaries);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CatalogueResponseDTO> getById(@PathVariable String id) {
        Catalogue catalogue = catalogueService.findById(id);
        User currentUser = getAuthenticatedUser();

        if (!catalogue.getUserId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(catalogueService.toResponseDTO(catalogue));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CatalogueResponseDTO> update(@PathVariable String id, @RequestBody @Valid CatalogueDTO dto) {
        Catalogue catalogue = catalogueService.findById(id);
        User currentUser = getAuthenticatedUser();

        if (!catalogue.getUserId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Catalogue updated = catalogueService.updateCatalogue(id, dto);
        return ResponseEntity.ok(catalogueService.toResponseDTO(updated));
    }

    @PostMapping("/{catalogueId}/elements")
    public ResponseEntity<CatalogueResponseDTO> addElement(
            @PathVariable String catalogueId,
            @RequestBody @Valid CatalogueElementDTO elementDTO
    ) {

        Catalogue catalogue = catalogueService.findById(catalogueId);
        User currentUser = getAuthenticatedUser();

        if (!catalogue.getUserId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Catalogue updated = catalogueService.saveElement(catalogueId, elementDTO);
        return ResponseEntity.ok(catalogueService.toResponseDTO(updated));
    }

    @PutMapping("/{catalogueId}/elements/{elementId}")
    public ResponseEntity<CatalogueResponseDTO> updateElement(
            @PathVariable String catalogueId,
            @PathVariable String elementId,
            @RequestBody @Valid CatalogueElementDTO elementDTO
    ) {

        Catalogue catalogue = catalogueService.findById(catalogueId);
        User currentUser = getAuthenticatedUser();

        if (!catalogue.getUserId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Catalogue updated = catalogueService.updateElement(catalogueId, elementId, elementDTO);
        return ResponseEntity.ok(catalogueService.toResponseDTO(updated));
    }

    @DeleteMapping("/{catalogueId}/elements/{elementId}")
    public ResponseEntity<CatalogueResponseDTO> deleteElement(
            @PathVariable String catalogueId,
            @PathVariable String elementId
    ){
        Catalogue catalogue = catalogueService.findById(catalogueId);
        User currentUser = getAuthenticatedUser();
        if (!catalogue.getUserId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Catalogue updated = catalogueService.removeElement(catalogueId, elementId);
        return ResponseEntity.ok(catalogueService.toResponseDTO(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        Catalogue catalogue = catalogueService.findById(id);
        User currentUser = getAuthenticatedUser();

        if (!catalogue.getUserId().equals(currentUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        catalogueService.deleteCatalogue(id);
        return ResponseEntity.noContent().build();
    }
}