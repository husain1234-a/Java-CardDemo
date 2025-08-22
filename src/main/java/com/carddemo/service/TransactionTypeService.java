package com.carddemo.service;

import com.carddemo.dto.TransactionTypeDto;
import com.carddemo.exception.ValidationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Transaction Type Service - Simulates DB2 Transaction Type Management
 * Translates COTRTLIC and COTRTUPC functionality
 */
@Service
public class TransactionTypeService {

    private final Map<String, TransactionTypeDto> transactionTypes = new HashMap<>();

    public TransactionTypeService() {
        // Initialize with sample data (simulates DB2 table)
        transactionTypes.put("01", new TransactionTypeDto("01", "Purchase", "Regular purchase transaction"));
        transactionTypes.put("02", new TransactionTypeDto("02", "Cash Advance", "Cash withdrawal transaction"));
        transactionTypes.put("03", new TransactionTypeDto("03", "Payment", "Payment transaction"));
        transactionTypes.put("04", new TransactionTypeDto("04", "Fee", "Fee transaction"));
        transactionTypes.put("05", new TransactionTypeDto("05", "Interest", "Interest charge"));
    }

    public List<TransactionTypeDto> getAllTransactionTypes() {
        return new ArrayList<>(transactionTypes.values());
    }

    public TransactionTypeDto getTransactionType(String typeCode) {
        TransactionTypeDto type = transactionTypes.get(typeCode);
        if (type == null) {
            throw new ValidationException("Transaction type not found: " + typeCode);
        }
        return type;
    }

    public void createTransactionType(TransactionTypeDto dto) {
        validateTransactionType(dto);
        transactionTypes.put(dto.getTypeCode(), dto);
    }

    public void updateTransactionType(String typeCode, TransactionTypeDto dto) {
        if (!transactionTypes.containsKey(typeCode)) {
            throw new ValidationException("Transaction type not found: " + typeCode);
        }
        validateTransactionType(dto);
        transactionTypes.put(typeCode, dto);
    }

    public void deleteTransactionType(String typeCode) {
        if (!transactionTypes.containsKey(typeCode)) {
            throw new ValidationException("Transaction type not found: " + typeCode);
        }
        transactionTypes.remove(typeCode);
    }

    private void validateTransactionType(TransactionTypeDto dto) {
        if (dto.getTypeCode() == null || dto.getTypeCode().trim().isEmpty()) {
            throw new ValidationException("Type code cannot be empty");
        }
        if (dto.getTypeName() == null || dto.getTypeName().trim().isEmpty()) {
            throw new ValidationException("Type name cannot be empty");
        }
    }
}