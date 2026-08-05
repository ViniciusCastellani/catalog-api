package io.github.ViniciusCastellani.catalog_api.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
public class SupabaseStorageService {

    @Value("${supabase.url}")
    private String supabaseUrl;

    @Value("${supabase.key}")
    private String supabaseKey;

    @Value("${supabase.bucket-name}")
    private String bucketName;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Envia o arquivo pro Supabase Storage e devolve a URL pública.
     *
     * @param folder subpasta dentro do bucket, ex: "elements" ou "backgrounds"
     */
    public String upload(MultipartFile file, String folder) {
        String path = folder + "/" + UUID.randomUUID() + extensionOf(file.getOriginalFilename());

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + supabaseKey);
        headers.set("apikey", supabaseKey);
        headers.setContentType(
                file.getContentType() != null
                        ? MediaType.parseMediaType(file.getContentType())
                        : MediaType.APPLICATION_OCTET_STREAM
        );

        try {
            HttpEntity<byte[]> request = new HttpEntity<>(file.getBytes(), headers);
            String uploadUrl = supabaseUrl + "/storage/v1/object/" + bucketName + "/" + path;

            ResponseEntity<String> response = restTemplate.exchange(uploadUrl, HttpMethod.POST, request, String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new IllegalArgumentException("Supabase recusou o upload da imagem.");
            }
        } catch (IOException e) {
            throw new IllegalArgumentException("Não consegui ler o arquivo enviado.");
        } catch (RestClientException e) {
            throw new IllegalArgumentException("Falha ao enviar a imagem pro Supabase: " + e.getMessage());
        }

        return supabaseUrl + "/storage/v1/object/public/" + bucketName + "/" + path;
    }

    public void deleteFileByUrl(String publicUrl) {
        if (publicUrl == null || publicUrl.isBlank() || !publicUrl.contains("/storage/v1/object/public/" + bucketName + "/")) {
            return; // Não é uma URL válida do Supabase deste bucket
        }

        // Extrai o caminho relativo (ex: "elements/uuid.jpg")
        String prefix = supabaseUrl + "/storage/v1/object/public/" + bucketName + "/";
        String path = publicUrl.replace(prefix, "");

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + supabaseKey);
        headers.set("apikey", supabaseKey);

        HttpEntity<Void> request = new HttpEntity<>(headers);
        String deleteUrl = supabaseUrl + "/storage/v1/object/" + bucketName + "/" + path;

        try {
            restTemplate.exchange(deleteUrl, HttpMethod.DELETE, request, Void.class);
        } catch (RestClientException e) {
            System.err.println("Aviso: Falha ao deletar arquivo no Supabase: " + e.getMessage());
        }
    }

    private String extensionOf(String filename) {
        if (filename == null || !filename.contains(".")) return "";
        return filename.substring(filename.lastIndexOf('.'));
    }
}