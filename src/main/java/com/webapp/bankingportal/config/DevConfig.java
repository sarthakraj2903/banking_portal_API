package com.webapp.bankingportal.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessagePreparator;

import jakarta.mail.internet.MimeMessage;
import java.io.InputStream;

/**
 * Development configuration that provides mock implementations
 * for external services (email, etc.) to run without Docker.
 */
@Slf4j
@Configuration
@Profile("dev")
public class DevConfig {

    /**
     * Mock JavaMailSender that logs emails instead of sending them.
     */
    @Bean
    public JavaMailSender javaMailSender() {
        return new JavaMailSender() {
            @Override
            public MimeMessage createMimeMessage() {
                return null;
            }

            @Override
            public MimeMessage createMimeMessage(InputStream contentStream) throws MailException {
                return null;
            }

            @Override
            public void send(MimeMessage mimeMessage) throws MailException {
                log.info("[DEV] Mock email sent (MimeMessage)");
            }

            @Override
            public void send(MimeMessage... mimeMessages) throws MailException {
                log.info("[DEV] Mock email sent ({} messages)", mimeMessages.length);
            }

            @Override
            public void send(MimeMessagePreparator mimeMessagePreparator) throws MailException {
                log.info("[DEV] Mock email sent (MimeMessagePreparator)");
            }

            @Override
            public void send(MimeMessagePreparator... mimeMessagePreparators) throws MailException {
                log.info("[DEV] Mock email sent ({} preparators)", mimeMessagePreparators.length);
            }

            @Override
            public void send(SimpleMailMessage simpleMessage) throws MailException {
                log.info("[DEV] Mock email sent to: {} subject: {}", 
                    simpleMessage.getTo(), simpleMessage.getSubject());
            }

            @Override
            public void send(SimpleMailMessage... simpleMessages) throws MailException {
                log.info("[DEV] Mock email sent ({} simple messages)", simpleMessages.length);
            }
        };
    }
}
