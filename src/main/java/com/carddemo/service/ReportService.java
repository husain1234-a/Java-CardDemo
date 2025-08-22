package com.carddemo.service;

import com.carddemo.dto.ReportRequest;
import com.carddemo.exception.ValidationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Report Service - Translates COBOL program CORPT00C
 * Handles transaction report generation
 */
@Service
public class ReportService {

    /**
     * Generate transaction report - Translates CORPT00C
     * @param request Report generation request
     * @return Report job ID or success message
     */
    public String generateReport(ReportRequest request) {
        validateReportRequest(request);

        if (!request.isConfirmed()) {
            throw new ValidationException("Please confirm to print the " + request.getReportType().toLowerCase() + " report");
        }

        // Calculate date range based on report type
        LocalDate startDate, endDate;
        switch (request.getReportType().toUpperCase()) {
            case "MONTHLY":
                YearMonth currentMonth = YearMonth.now();
                startDate = currentMonth.atDay(1);
                endDate = currentMonth.atEndOfMonth();
                break;
            case "YEARLY":
                int currentYear = LocalDate.now().getYear();
                startDate = LocalDate.of(currentYear, 1, 1);
                endDate = LocalDate.of(currentYear, 12, 31);
                break;
            case "CUSTOM":
                startDate = request.getStartDate();
                endDate = request.getEndDate();
                validateCustomDateRange(startDate, endDate);
                break;
            default:
                throw new ValidationException("Select a report type to print report");
        }

        // Simulate batch job submission (in real implementation, this would trigger Spring Batch job)
        String jobId = "TRNRPT" + System.currentTimeMillis();
        
        return request.getReportType() + " report submitted for printing. Job ID: " + jobId;
    }

    /**
     * Validate report request
     */
    private void validateReportRequest(ReportRequest request) {
        if (request.getReportType() == null || request.getReportType().trim().isEmpty()) {
            throw new ValidationException("Select a report type to print report");
        }
    }

    /**
     * Validate custom date range
     */
    private void validateCustomDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            throw new ValidationException("Start Date can NOT be empty");
        }
        if (endDate == null) {
            throw new ValidationException("End Date can NOT be empty");
        }
        if (startDate.isAfter(endDate)) {
            throw new ValidationException("Start Date cannot be after End Date");
        }
    }
}