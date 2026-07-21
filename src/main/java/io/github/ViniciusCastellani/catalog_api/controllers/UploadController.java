package io.github.ViniciusCastellani.catalog_api.controllers;

import io.github.ViniciusCastellani.catalog_api.services.SupabaseStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/uploads")
public class UploadController {

    private static final long MAX_SIZE_BYTES = 5L * 1024 * 1024; // 5MB

    @Autowired
    private SupabaseStorageService storageService;

    @PostMapping
    public ResponseEntity<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Nenhum arquivo enviado.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Só é permitido enviar imagens.");
        }

        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new IllegalArgumentException("Imagem muito grande (máximo 5MB).");
        }

        String url = storageService.upload(file, "catalog-images");
        return ResponseEntity.ok(Map.of("url", url));
    }
}