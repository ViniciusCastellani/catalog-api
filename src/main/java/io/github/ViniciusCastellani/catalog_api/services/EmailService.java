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

    private final RestClient restClient = RestClient.create("https://api.sendgrid.com");

    @Value("${app.mail.from}")
    private String fromAddress;

    @Value("${app.frontend.reset-password-url}")
    private String resetPasswordUrl;

    @Value("${sendgrid.api.key:}")
    private String sendgridApiKey;

    public boolean isConfigured() {
        return sendgridApiKey != null && !sendgridApiKey.isBlank();
    }

    public void sendPasswordResetEmail(String toEmail, String token) {
        if (!isConfigured()) {
            logger.warn("SendGrid não configurado. Link de recuperação para {}: {}?token={}",
                    toEmail, resetPasswordUrl, token);
            return;
        }

        String link = resetPasswordUrl + "?token=" + token;
        String html = "<p>Você solicitou a recuperação da sua senha.</p>"
                + "<p>Clique no link abaixo para definir uma nova senha (válido por 15 minutos):</p>"
                + "<p><a href=\"" + link + "\">" + link + "</a></p>"
                + "<p>Se você não solicitou isso, apenas ignore este e-mail.</p>";

        Map<String, Object> body = Map.of(
                "personalizations", List.of(Map.of("to", List.of(Map.of("email", toEmail)))),
                "from", Map.of("email", fromAddress),
                "subject", "Recuperação de senha - Catalog API",
                "content", List.of(Map.of("type", "text/html", "value", html))
        );

        try {
            restClient.post()
                    .uri("/v3/mail/send")
                    .header("Authorization", "Bearer " + sendgridApiKey)
                    .header("Content-Type", "application/json")
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            logger.error("Falha ao enviar e-mail via SendGrid para {}: {}", toEmail, e.getMessage());
        }
    }
}