package com.pulsetrack.notification.service;

import com.pulsetrack.incident.entity.Incident;
import com.pulsetrack.monitor.entity.Monitor;
import com.pulsetrack.notification.util.EmailTemplate;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailNotificationServiceImpl implements NotificationService {

    private final JavaMailSender mailSender;
    
    // We expect the property default is injected, but we'll hardcode the sender for this MVP or use a generic one
    private static final String FROM_EMAIL = "noreply@pulsetrack.com";

    @Async("mailTaskExecutor")
    @Override
    public void sendIncidentOpenEmail(Monitor monitor, Incident incident) {
        String to = monitor.getOwner().getEmail();
        String subject = "URGENT: API Down - " + monitor.getName();
        String content = EmailTemplate.buildIncidentOpenTemplate(monitor, incident);

        sendEmail(to, subject, content);
    }

    @Async("mailTaskExecutor")
    @Override
    public void sendIncidentResolvedEmail(Monitor monitor, Incident incident) {
        String to = monitor.getOwner().getEmail();
        String subject = "RESOLVED: API Recovered - " + monitor.getName();
        String content = EmailTemplate.buildIncidentResolvedTemplate(monitor, incident);

        sendEmail(to, subject, content);
    }

    private void sendEmail(String to, String subject, String content) {
        try {
            if (mailSender instanceof JavaMailSenderImpl) {
                JavaMailSenderImpl impl = (JavaMailSenderImpl) mailSender;
                log.info("SMTP Host: {}", impl.getHost());
                log.info("SMTP Port: {}", impl.getPort());
            } else {
                log.info("SMTP Host/Port info not available (not JavaMailSenderImpl)");
            }
            log.info("Recipient Email: {}", to);
            log.info("Subject: {}", subject);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(FROM_EMAIL);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(content, true); // true indicates HTML
            
            log.info("Before javaMailSender.send()");
            mailSender.send(message);
            log.info("After javaMailSender.send()");
            log.info("Successfully sent email to {} with subject '{}'", to, subject);
        } catch (MessagingException e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage(), e);
        } catch (Exception e) {
            log.error("Unexpected error occurred while sending email to {}: {}", to, e.getMessage(), e);
        }
    }
}
