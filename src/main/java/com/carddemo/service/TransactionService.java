package com.carddemo.service;

import com.carddemo.dto.TransactionDto;
import com.carddemo.dto.TransactionListResponse;
import com.carddemo.dto.TransactionCreateRequest;
import com.carddemo.exception.TransactionNotFoundException;
import com.carddemo.exception.ValidationException;
import com.carddemo.model.Transaction;
import com.carddemo.repository.TransactionRepository;
import com.carddemo.repository.CardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Transaction Service - Translates COBOL programs COTRN00C, COTRN01C, COTRN02C
 * Handles transaction list, view, and add operations
 */
@Service
@Transactional
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private CardRepository cardRepository;

    private static final int PAGE_SIZE = 10; // Matches COBOL screen size

    /**
     * Get paginated transaction list - Translates COTRN00C
     * @param startTransactionId Starting transaction ID for pagination
     * @param page Page number (0-based)
     * @return TransactionListResponse with pagination info
     */
    public TransactionListResponse getTransactionList(String startTransactionId, int page) {
        Pageable pageable = PageRequest.of(0, PAGE_SIZE);
        Page<Transaction> transactionPage;

        if (startTransactionId != null && !startTransactionId.trim().isEmpty()) {
            // Validate transaction ID is numeric
            if (!startTransactionId.matches("\\d+")) {
                throw new ValidationException("Tran ID must be Numeric");
            }
            transactionPage = transactionRepository.findTransactionsFromId(startTransactionId, pageable);
        } else {
            transactionPage = transactionRepository.findAllTransactionsOrdered(pageable);
        }

        List<TransactionDto> transactions = transactionPage.getContent().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        String firstTransactionId = transactions.isEmpty() ? null : transactions.get(0).getTransactionId();
        String lastTransactionId = transactions.isEmpty() ? null : transactions.get(transactions.size() - 1).getTransactionId();

        return new TransactionListResponse(
                transactions,
                page + 1, // Convert to 1-based for display
                (int) Math.ceil((double) transactionPage.getTotalElements() / PAGE_SIZE),
                transactionPage.hasNext(),
                transactionPage.hasPrevious(),
                firstTransactionId,
                lastTransactionId
        );
    }

    /**
     * Get transaction by ID - Translates COTRN01C
     * @param transactionId Transaction ID to retrieve
     * @return TransactionDto
     */
    public TransactionDto getTransactionById(String transactionId) {
        if (transactionId == null || transactionId.trim().isEmpty()) {
            throw new ValidationException("Tran ID can NOT be empty");
        }

        Transaction transaction = transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException(transactionId));

        return convertToDto(transaction);
    }

    /**
     * Create new transaction - Translates COTRN02C
     * @param request Transaction creation request
     * @return Created transaction ID
     */
    public String createTransaction(TransactionCreateRequest request) {
        validateTransactionRequest(request);

        if (!request.isConfirmed()) {
            throw new ValidationException("Confirm to add this transaction");
        }

        // Validate card number exists
        if (request.getCardNumber() != null && !request.getCardNumber().trim().isEmpty()) {
            if (!cardRepository.existsByCardNumber(request.getCardNumber())) {
                throw new ValidationException("Card Number NOT found");
            }
        }

        // Generate new transaction ID
        String maxId = transactionRepository.findMaxTransactionId();
        long newId = (maxId != null) ? Long.parseLong(maxId) + 1 : 1;
        String transactionId = String.format("%016d", newId);

        // Create transaction
        Transaction transaction = new Transaction();
        transaction.setTransactionId(transactionId);
        transaction.setTransactionTypeCode(request.getTypeCode());
        transaction.setCategoryCode(request.getCategoryCode());
        transaction.setSource(request.getSource());
        transaction.setDescription(request.getDescription());
        transaction.setAmount(request.getAmount());
        transaction.setCardNumber(request.getCardNumber());
        transaction.setMerchantId(request.getMerchantId());
        transaction.setMerchantName(request.getMerchantName());
        transaction.setMerchantCity(request.getMerchantCity());
        transaction.setMerchantZip(request.getMerchantZip());
        
        // Convert dates to timestamps
        transaction.setOriginalTimestamp(request.getOriginalDate().atStartOfDay());
        transaction.setProcessedTimestamp(request.getProcessedDate().atStartOfDay());

        transactionRepository.save(transaction);
        return transactionId;
    }

    /**
     * Validate transaction creation request - Matches COTRN02C validation logic
     */
    private void validateTransactionRequest(TransactionCreateRequest request) {
        // Validate account ID or card number
        if ((request.getAccountId() == null || request.getAccountId().trim().isEmpty()) &&
            (request.getCardNumber() == null || request.getCardNumber().trim().isEmpty())) {
            throw new ValidationException("Account or Card Number must be entered");
        }

        // Validate account ID is numeric if provided
        if (request.getAccountId() != null && !request.getAccountId().trim().isEmpty()) {
            if (!request.getAccountId().matches("\\d+")) {
                throw new ValidationException("Account ID must be Numeric");
            }
        }

        // Validate card number is numeric if provided
        if (request.getCardNumber() != null && !request.getCardNumber().trim().isEmpty()) {
            if (!request.getCardNumber().matches("\\d+")) {
                throw new ValidationException("Card Number must be Numeric");
            }
        }

        // Validate required fields
        if (request.getTypeCode() == null || request.getTypeCode().trim().isEmpty()) {
            throw new ValidationException("Type CD can NOT be empty");
        }
        if (request.getCategoryCode() == null || request.getCategoryCode().trim().isEmpty()) {
            throw new ValidationException("Category CD can NOT be empty");
        }
        if (request.getSource() == null || request.getSource().trim().isEmpty()) {
            throw new ValidationException("Source can NOT be empty");
        }
        if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
            throw new ValidationException("Description can NOT be empty");
        }
        if (request.getAmount() == null) {
            throw new ValidationException("Amount can NOT be empty");
        }
        if (request.getOriginalDate() == null) {
            throw new ValidationException("Orig Date can NOT be empty");
        }
        if (request.getProcessedDate() == null) {
            throw new ValidationException("Proc Date can NOT be empty");
        }
        if (request.getMerchantId() == null || request.getMerchantId().trim().isEmpty()) {
            throw new ValidationException("Merchant ID can NOT be empty");
        }
        if (request.getMerchantName() == null || request.getMerchantName().trim().isEmpty()) {
            throw new ValidationException("Merchant Name can NOT be empty");
        }
        if (request.getMerchantCity() == null || request.getMerchantCity().trim().isEmpty()) {
            throw new ValidationException("Merchant City can NOT be empty");
        }
        if (request.getMerchantZip() == null || request.getMerchantZip().trim().isEmpty()) {
            throw new ValidationException("Merchant Zip can NOT be empty");
        }

        // Validate numeric fields
        if (!request.getTypeCode().matches("\\d+")) {
            throw new ValidationException("Type CD must be Numeric");
        }
        if (!request.getCategoryCode().matches("\\d+")) {
            throw new ValidationException("Category CD must be Numeric");
        }
        if (!request.getMerchantId().matches("\\d+")) {
            throw new ValidationException("Merchant ID must be Numeric");
        }

        // Validate amount format
        if (request.getAmount().compareTo(BigDecimal.ZERO) == 0) {
            throw new ValidationException("Amount should be in format -99999999.99");
        }
    }

    /**
     * Convert Transaction entity to DTO
     */
    private TransactionDto convertToDto(Transaction transaction) {
        return new TransactionDto(
                transaction.getTransactionId(),
                transaction.getTransactionTypeCode(),
                transaction.getCategoryCode(),
                transaction.getSource(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getMerchantId(),
                transaction.getMerchantName(),
                transaction.getMerchantCity(),
                transaction.getMerchantZip(),
                transaction.getCardNumber(),
                transaction.getOriginalTimestamp(),
                transaction.getProcessedTimestamp()
        );
    }
}