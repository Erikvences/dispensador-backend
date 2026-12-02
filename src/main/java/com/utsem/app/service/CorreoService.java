package com.utsem.app.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class CorreoService {

    private static final Logger log = LoggerFactory.getLogger(CorreoService.class);

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String remitente;

    public CorreoService(ObjectProvider<JavaMailSender> mailSender,
            @Value("${app.mail.from:}") String remitente) {
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    /** Envía el código de verificación. Nunca registra el código ni credenciales. */
    public boolean enviarCodigoVerificacion(String destino, String codigo, int minutosVigencia) {
        JavaMailSender sender = mailSender.getIfAvailable();

        if (sender == null) {
            log.warn("Correo no configurado. Email verification skipped.");
            return true;  // No bloquea si no hay configuración
        }

        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            if (!remitente.isBlank()) {
                mensaje.setFrom(remitente);
            }
            mensaje.setTo(destino);
            mensaje.setSubject("Código de verificación - Dispensador UTSEM");
            mensaje.setText("Tu código de verificación es: " + codigo + "\n\n"
                    + "Vence en " + minutosVigencia + " minutos. "
                    + "Si no solicitaste este código, ignora este mensaje.");
            sender.send(mensaje);
            log.info("Correo de verificación enviado exitosamente a: {}", destino);
            return true;
        } catch (Exception ex) {
            log.warn("No se pudo enviar correo a {}, pero continuamos: {}", 
                destino, ex.getMessage());
            return true;  // No bloquea aunque falle el email
        }
    }
}
