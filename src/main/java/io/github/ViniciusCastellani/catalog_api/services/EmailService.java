package io.github.ViniciusCastellani.catalog_api.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromAddress;

    @Value("${app.frontend.reset-password-url}")
    private String resetPasswordUrl;

    @Value("${spring.mail.username:}")
    private String smtpUsername;

    public boolean isConfigured() {
        return smtpUsername != null && !smtpUsername.isBlank();
    }

    public void sendPasswordResetEmail(String toEmail, String token) {
        if (!isConfigured()) {
          logger.warn("SMTP não configurado. Link de recuperação para {}: {}?token={}",
                    toEmail, resetPasswordUrl, token);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(toEmail);
        message.setSubject("Recuperação de senha - Catalog API");
        message.setText(
                "Você solicitou a recuperação da sua senha.\n\n" +
                        "Clique no link abaixo para definir uma nova senha (válido por 15 minutos):\n" +
                        resetPasswordUrl + "?token=" + token + "\n\n" +
                        "Se você não solicitou isso, apenas ignore este e-mail."
        );

        mailSender.send(message);
    }
}