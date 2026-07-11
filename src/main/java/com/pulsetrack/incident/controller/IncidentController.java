package com.pulsetrack.incident.controller;

import com.pulsetrack.common.dto.ApiResponse;
import com.pulsetrack.incident.dto.IncidentDto;
import com.pulsetrack.incident.service.IncidentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import jakarta.mail.internet.MimeMessage;

import java.util.List;

@RestController
@RequestMapping("/api/v1/incidents")
@RequiredArgsConstructor
@Tag(name = "Incidents", description = "Endpoints for API incidents and downtime tracking")
public class IncidentController {

    private final IncidentService incidentService;
    private final JavaMailSender mailSender;

    @GetMapping
    @Operation(summary = "Get all incidents", description = "Retrieves all downtime incidents across all monitors owned by the authenticated user.")
    public ResponseEntity<ApiResponse<List<IncidentDto>>> getAllIncidents(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<IncidentDto> response = incidentService.getAllIncidents(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.<List<IncidentDto>>builder()
                .success(true)
                .message("Incidents retrieved successfully")
                .data(response)
                .build());
    }

    @GetMapping("/test-email")
    @io.swagger.v3.oas.annotations.Hidden
    public ResponseEntity<String> testEmail(@RequestParam String to) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom("noreply@pulsetrack.com");
            helper.setTo(to);
            helper.setSubject("Test Email from PulseTrack");
            helper.setText("<h1>It works!</h1><p>Your SMTP configuration is perfectly working.</p>", true);
            mailSender.send(message);
            return ResponseEntity.ok("Email successfully sent to " + to + ". Check your Mailtrap inbox!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Failed to send email: " + e.getMessage());
        }
    }
}
