package com.carddemo.controller;

import com.carddemo.dto.TransactionDto;
import com.carddemo.dto.TransactionListResponse;
import com.carddemo.dto.TransactionCreateRequest;
import com.carddemo.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Transaction Controller - REST API endpoints for transaction management
 * Translates CICS transactions CT00, CT01, CT02 to REST APIs
 */
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    /**
     * Get transaction list with pagination - CT00 (COTRN00C)
     * @param startId Starting transaction ID for pagination
     * @param page Page number (default 0)
     * @return Paginated transaction list
     */
    @GetMapping
    public ResponseEntity<TransactionListResponse> getTransactionList(
            @RequestParam(required = false) String startId,
            @RequestParam(defaultValue = "0") int page) {
        
        TransactionListResponse response = transactionService.getTransactionList(startId, page);
        return ResponseEntity.ok(response);
    }

    /**
     * Get transaction by ID - CT01 (COTRN01C)
     * @param transactionId Transaction ID to retrieve
     * @return Transaction details
     */
    @GetMapping("/{transactionId}")
    public ResponseEntity<TransactionDto> getTransactionById(@PathVariable String transactionId) {
        TransactionDto transaction = transactionService.getTransactionById(transactionId);
        return ResponseEntity.ok(transaction);
    }

    /**
     * Create new transaction - CT02 (COTRN02C)
     * @param request Transaction creation request
     * @return Created transaction ID and success message
     */
    @PostMapping
    public ResponseEntity<Map<String, String>> createTransaction(@RequestBody TransactionCreateRequest request) {
        String transactionId = transactionService.createTransaction(request);
        
        Map<String, String> response = Map.of(
            "message", "Transaction added successfully. Your Tran ID is " + transactionId + ".",
            "transactionId", transactionId
        );
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Navigate to previous page - PF7 equivalent
     * @param firstId First transaction ID from current page
     * @param page Current page number
     * @return Previous page of transactions
     */
    @GetMapping("/previous")
    public ResponseEntity<TransactionListResponse> getPreviousPage(
            @RequestParam String firstId,
            @RequestParam int page) {
        
        if (page <= 1) {
            return ResponseEntity.badRequest().build();
        }
        
        TransactionListResponse response = transactionService.getTransactionList(firstId, page - 2);
        return ResponseEntity.ok(response);
    }

    /**
     * Navigate to next page - PF8 equivalent
     * @param lastId Last transaction ID from current page
     * @param page Current page number
     * @return Next page of transactions
     */
    @GetMapping("/next")
    public ResponseEntity<TransactionListResponse> getNextPage(
            @RequestParam String lastId,
            @RequestParam int page) {
        
        TransactionListResponse response = transactionService.getTransactionList(lastId, page);
        return ResponseEntity.ok(response);
    }
}