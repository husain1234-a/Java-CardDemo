package com.carddemo.controller;

import com.carddemo.dto.ReportRequest;
import com.carddemo.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Report Controller - REST API endpoints for transaction reports
 * Translates CICS transaction CR00 to REST API
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    /**
     * Generate transaction report - CR00 (CORPT00C)
     * @param request Report generation request
     * @return Report generation confirmation
     */
    @PostMapping("/transactions")
    public ResponseEntity<Map<String, String>> generateTransactionReport(@RequestBody ReportRequest request) {
        String message = reportService.generateReport(request);
        
        Map<String, String> response = Map.of("message", message);
        return ResponseEntity.ok(response);
    }
}