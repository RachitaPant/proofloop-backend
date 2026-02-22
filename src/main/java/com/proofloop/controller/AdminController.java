package com.proofloop.controller;

import com.proofloop.dto.AnalyticsResponse;
import com.proofloop.entity.Request;
import com.proofloop.service.AnalyticsService;
import com.proofloop.service.RequestService;
import com.proofloop.service.SlaEscalationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AnalyticsService analyticsService;
    private final RequestService requestService;
    private final SlaEscalationService slaEscalationService; // NEW

    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsResponse> getAnalytics() {
        return ResponseEntity.ok(analyticsService.getAnalytics());
    }

    @GetMapping("/requests")
    public ResponseEntity<List<Request>> getAllRequests() {
        return ResponseEntity.ok(requestService.getAllRequests());
    }

    // NEW: Manually trigger SLA escalation check (useful for testing)
    @PostMapping("/trigger-sla-check")
    public ResponseEntity<Map<String, String>> triggerSlaCheck() {
        slaEscalationService.triggerEscalationCheck();
        return ResponseEntity.ok(Map.of("message", "SLA escalation check triggered"));
    }
}
