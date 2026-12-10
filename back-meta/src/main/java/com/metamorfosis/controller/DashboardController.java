package com.metamorfosis.controller;

import com.metamorfosis.dto.response.AccessTrendResponse;
import com.metamorfosis.dto.response.AsistenciaResponse;
import com.metamorfosis.dto.response.DashboardStatsResponse;
import com.metamorfosis.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    public ResponseEntity<List<DashboardStatsResponse>> getStats() {
        return ResponseEntity.ok(dashboardService.getStats());
    }

    @GetMapping("/access-trend")
    public ResponseEntity<List<AccessTrendResponse>> getAccessTrend() {
        return ResponseEntity.ok(dashboardService.getAccessTrend());
    }

    @GetMapping("/recent-access")
    public ResponseEntity<List<AsistenciaResponse>> getRecentAccess() {
        return ResponseEntity.ok(dashboardService.getRecentAccess());
    }
}
