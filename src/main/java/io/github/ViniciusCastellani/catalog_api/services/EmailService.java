package io.github.ViniciusCastellani.catalog_api.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final RestClient restClient = RestClient.create("https://api.resend.com");

    @Value("${app.mail.from}")
    private String fromAddress;

    @Value("${app.frontend.reset-password-url}")
    private String resetPasswordUrl;

    @Value("${resend.api.key:}")
    private String resendApiKey;

    public boolean isConfigured() {
        return resendApiKey != null && !resendApiKey.isBlank();
    }

    public void sendPasswordResetEmail(String toEmail, String token) {
        if (!isConfigured()) {
            logger.warn("Resend não configurado. Link de recuperação para {}: {}?token={}",
                    toEmail, resetPasswordUrl, token);
            return;
        }

        String link = resetPasswordUrl + "?token=" + token;
        String html = "<p>Você solicitou a recuperação da sua senha.</p>"
                + "<p>Clique no link abaixo para definir uma nova senha (válido por 15 minutos):</p>"
                + "<p><a href=\"" + link + "\">" + link + "</a></p>"
                + "<p>Se você não solicitou isso, apenas ignore este e-mail.</p>";

        Map<String, Object> body = Map.of(
                "from", fromAddress,
                "to", List.of(toEmail),
                "subject", "Recuperação de senha - Catalog API",
                "html", html
        );

        try {
            restClient.post()
                    .uri("/emails")
                    .header("Authorization", "Bearer " + resendApiKey)
                    .header("Content-Type", "application/json")
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            logger.error("Falha ao enviar e-mail via Resend para {}: {}", toEmail, e.getMessage());
        }
    }
}