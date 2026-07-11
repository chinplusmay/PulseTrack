package com.pulsetrack.notification.util;

import com.pulsetrack.incident.entity.Incident;
import com.pulsetrack.monitor.entity.Monitor;

public class EmailTemplate {

    public static String buildIncidentOpenTemplate(Monitor monitor, Incident incident) {
        return "<html>" +
                "<body style='font-family: Arial, sans-serif;'>" +
                "  <h2 style='color: #d9534f;'>API Down Alert</h2>" +
                "  <p>Hello,</p>" +
                "  <p>We detected that your API is down.</p>" +
                "  <ul>" +
                "    <li><strong>Monitor Name:</strong> " + monitor.getName() + "</li>" +
                "    <li><strong>URL:</strong> <a href='" + monitor.getUrl() + "'>" + monitor.getUrl() + "</a></li>" +
                "    <li><strong>Failure Reason:</strong> " + incident.getReason() + "</li>" +
                "    <li><strong>Time:</strong> " + incident.getStartTime() + "</li>" +
                "  </ul>" +
                "  <p>Please check your application as soon as possible.</p>" +
                "  <p>Thanks,<br/>PulseTrack Team</p>" +
                "</body>" +
                "</html>";
    }

    public static String buildIncidentResolvedTemplate(Monitor monitor, Incident incident) {
        return "<html>" +
                "<body style='font-family: Arial, sans-serif;'>" +
                "  <h2 style='color: #5cb85c;'>API Recovered</h2>" +
                "  <p>Hello,</p>" +
                "  <p>Good news! Your API has recovered and is now responding normally.</p>" +
                "  <ul>" +
                "    <li><strong>Monitor Name:</strong> " + monitor.getName() + "</li>" +
                "    <li><strong>URL:</strong> <a href='" + monitor.getUrl() + "'>" + monitor.getUrl() + "</a></li>" +
                "    <li><strong>Downtime Duration:</strong> " + incident.getDowntimeDuration() + " seconds</li>" +
                "    <li><strong>Recovery Time:</strong> " + incident.getEndTime() + "</li>" +
                "  </ul>" +
                "  <p>Thanks,<br/>PulseTrack Team</p>" +
                "</body>" +
                "</html>";
    }
}
