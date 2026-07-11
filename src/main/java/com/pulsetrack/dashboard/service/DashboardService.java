package com.pulsetrack.dashboard.service;

import com.pulsetrack.dashboard.dto.DashboardResponse;

public interface DashboardService {
    DashboardResponse getDashboardData(String userEmail);
}
