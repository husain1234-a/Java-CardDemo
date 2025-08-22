package com.carddemo.controller;

import com.carddemo.dto.TransactionTypeDto;
import com.carddemo.service.TransactionTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Transaction Type Controller - Translates COTRTLIC and COTRTUPC transactions
 */
@RestController
@RequestMapping("/api/transaction-types")
public class TransactionTypeController {

    @Autowired
    private TransactionTypeService transactionTypeService;

    @GetMapping
    public ResponseEntity<List<TransactionTypeDto>> getAllTransactionTypes() {
        List<TransactionTypeDto> types = transactionTypeService.getAllTransactionTypes();
        return ResponseEntity.ok(types);
    }

    @GetMapping("/{typeCode}")
    public ResponseEntity<TransactionTypeDto> getTransactionType(@PathVariable String typeCode) {
        TransactionTypeDto type = transactionTypeService.getTransactionType(typeCode);
        return ResponseEntity.ok(type);
    }

    @PostMapping
    public ResponseEntity<Void> createTransactionType(@RequestBody TransactionTypeDto dto) {
        transactionTypeService.createTransactionType(dto);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{typeCode}")
    public ResponseEntity<Void> updateTransactionType(@PathVariable String typeCode, @RequestBody TransactionTypeDto dto) {
        transactionTypeService.updateTransactionType(typeCode, dto);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{typeCode}")
    public ResponseEntity<Void> deleteTransactionType(@PathVariable String typeCode) {
        transactionTypeService.deleteTransactionType(typeCode);
        return ResponseEntity.ok().build();
    }
}