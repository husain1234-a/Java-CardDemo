package com.carddemo.controller;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Batch Job Controller - REST API endpoints for batch job execution
 * Provides endpoints to trigger batch jobs equivalent to mainframe JCL jobs
 */
@RestController
@RequestMapping("/api/batch")
public class BatchJobController {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    @Qualifier("processTransactionsJob")
    private Job processTransactionsJob;

    @Autowired
    @Qualifier("calculateInterestJob")
    private Job calculateInterestJob;

    /**
     * Execute transaction processing job - Equivalent to POSTTRAN JCL
     * @return Job execution result
     */
    @PostMapping("/process-transactions")
    public ResponseEntity<Map<String, String>> processTransactions() {
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters();
            
            jobLauncher.run(processTransactionsJob, jobParameters);
            
            Map<String, String> response = Map.of(
                "message", "Transaction processing job started successfully",
                "jobName", "processTransactionsJob"
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = Map.of(
                "error", "Failed to start transaction processing job",
                "details", e.getMessage()
            );
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * Execute interest calculation job - Equivalent to INTCALC JCL
     * @return Job execution result
     */
    @PostMapping("/calculate-interest")
    public ResponseEntity<Map<String, String>> calculateInterest() {
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("time", System.currentTimeMillis())
                    .toJobParameters();
            
            jobLauncher.run(calculateInterestJob, jobParameters);
            
            Map<String, String> response = Map.of(
                "message", "Interest calculation job started successfully",
                "jobName", "calculateInterestJob"
            );
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> response = Map.of(
                "error", "Failed to start interest calculation job",
                "details", e.getMessage()
            );
            return ResponseEntity.internalServerError().body(response);
        }
    }
}