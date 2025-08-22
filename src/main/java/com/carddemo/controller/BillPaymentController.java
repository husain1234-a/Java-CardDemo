package com.carddemo.controller;

import com.carddemo.dto.BillPaymentRequest;
import com.carddemo.service.BillPaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Bill Payment Controller - REST API endpoints for bill payment
 * Translates CICS transaction CB00 to REST API
 */
@RestController
@RequestMapping("/api/billpayment")
public class BillPaymentController {

    @Autowired
    private BillPaymentService billPaymentService;

    /**
     * Get account balance for bill payment - CB00 (COBIL00C)
     * @param accountId Account ID
     * @return Current account balance
     */
    @GetMapping("/balance/{accountId}")
    public ResponseEntity<Map<String, Object>> getAccountBalance(@PathVariable String accountId) {
        BigDecimal balance = billPaymentService.getAccountBalance(accountId);
        
        Map<String, Object> response = Map.of(
            "accountId", accountId,
            "currentBalance", balance
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Process bill payment - CB00 (COBIL00C)
     * @param request Bill payment request
     * @return Payment confirmation
     */
    @PostMapping
    public ResponseEntity<Map<String, String>> processBillPayment(@RequestBody BillPaymentRequest request) {
        String message = billPaymentService.processBillPayment(request);
        
        Map<String, String> response = Map.of("message", message);
        return ResponseEntity.ok(response);
    }
}