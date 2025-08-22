package com.carddemo.service;

import com.carddemo.dto.BillPaymentRequest;
import com.carddemo.exception.ValidationException;
import com.carddemo.model.Account;
import com.carddemo.model.Transaction;
import com.carddemo.repository.AccountRepository;
import com.carddemo.repository.TransactionRepository;
import com.carddemo.repository.CardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Bill Payment Service - Translates COBOL program COBIL00C
 * Handles bill payment processing
 */
@Service
@Transactional
public class BillPaymentService {

    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private CardRepository cardRepository;

    /**
     * Process bill payment - Translates COBIL00C
     * @param request Bill payment request
     * @return Payment confirmation with transaction ID
     */
    public String processBillPayment(BillPaymentRequest request) {
        validateBillPaymentRequest(request);

        if (!request.isConfirmed()) {
            throw new ValidationException("Confirm to make a bill payment");
        }

        // Find account
        Account account = accountRepository.findByAccountId(request.getAccountId())
                .orElseThrow(() -> new ValidationException("Account ID NOT found"));

        // Check if there's a balance to pay
        if (account.getCurrentBalance().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("You have nothing to pay");
        }

        // Get card number for the account (simplified - taking first card)
        String cardNumber = cardRepository.findByAccountId(request.getAccountId())
                .stream()
                .findFirst()
                .map(card -> card.getCardNumber())
                .orElse("0000000000000000");

        // Generate new transaction ID
        String maxId = transactionRepository.findMaxTransactionId();
        long newId = (maxId != null) ? Long.parseLong(maxId) + 1 : 1;
        String transactionId = String.format("%016d", newId);

        // Create bill payment transaction
        Transaction transaction = new Transaction();
        transaction.setTransactionId(transactionId);
        transaction.setTransactionTypeCode("02"); // Bill payment type
        transaction.setCategoryCode("2"); // Bill payment category
        transaction.setSource("POS TERM");
        transaction.setDescription("BILL PAYMENT - ONLINE");
        transaction.setAmount(account.getCurrentBalance().negate()); // Negative amount for payment
        transaction.setCardNumber(cardNumber);
        transaction.setMerchantId("999999999");
        transaction.setMerchantName("BILL PAYMENT");
        transaction.setMerchantCity("N/A");
        transaction.setMerchantZip("N/A");
        transaction.setOriginalTimestamp(LocalDateTime.now());
        transaction.setProcessedTimestamp(LocalDateTime.now());

        transactionRepository.save(transaction);

        // Update account balance to zero
        account.setCurrentBalance(BigDecimal.ZERO);
        accountRepository.save(account);

        return "Payment successful. Your Transaction ID is " + transactionId + ".";
    }

    /**
     * Get account balance for display
     * @param accountId Account ID
     * @return Current account balance
     */
    public BigDecimal getAccountBalance(String accountId) {
        if (accountId == null || accountId.trim().isEmpty()) {
            throw new ValidationException("Acct ID can NOT be empty");
        }

        Account account = accountRepository.findByAccountId(accountId)
                .orElseThrow(() -> new ValidationException("Account ID NOT found"));

        return account.getCurrentBalance();
    }

    /**
     * Validate bill payment request
     */
    private void validateBillPaymentRequest(BillPaymentRequest request) {
        if (request.getAccountId() == null || request.getAccountId().trim().isEmpty()) {
            throw new ValidationException("Acct ID can NOT be empty");
        }
    }
}