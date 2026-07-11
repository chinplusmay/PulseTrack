package com.pulsetrack.notification.service;

import com.pulsetrack.incident.entity.Incident;
import com.pulsetrack.monitor.entity.Monitor;

public interface NotificationService {
    void sendIncidentOpenEmail(Monitor monitor, Incident incident);
    void sendIncidentResolvedEmail(Monitor monitor, Incident incident);
}
