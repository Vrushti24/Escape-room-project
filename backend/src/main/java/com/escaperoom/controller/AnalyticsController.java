package com.escaperoom.controller;

import com.escaperoom.model.Analytics;
import com.escaperoom.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    /** Full dashboard stats — escape rate, avg time, per-room breakdown */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        return ResponseEntity.ok(analyticsService.getDashboardStats());
    }

    /** Record analytics for a completed session */
    @PostMapping("/record/{sessionId}")
    public ResponseEntity<Analytics> record(@PathVariable Long sessionId) {
        return ResponseEntity.ok(analyticsService.recordSession(sessionId));
    }

    /** All analytics records */
    @GetMapping
    public ResponseEntity<List<Analytics>> getAll() {
        return ResponseEntity.ok(analyticsService.getAllAnalytics());
    }
}
