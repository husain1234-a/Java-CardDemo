package com.carddemo.service;

import com.carddemo.model.Card;
import com.carddemo.repository.CardRepository;
import com.carddemo.exception.CardNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Card Service - Translated from COCRDLIC, COCRDSLC, COCRDUPC
 * Business logic for card operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CardService {

    private final CardRepository cardRepository;

    /**
     * Find card by card number - equivalent to VSAM read by key
     * Translated from COCRDSLC 9100-GETCARD-BYACCTCARD
     */
    @Transactional(readOnly = true)
    public Card findByCardNumber(String cardNumber) {
        log.debug("Finding card by number: {}", cardNumber);
        
        return cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(() -> new CardNotFoundException("Card not found: " + cardNumber));
    }

    /**
     * Find cards by account ID - equivalent to VSAM read via AIX
     * Translated from COCRDLIC filtering logic
     */
    @Transactional(readOnly = true)
    public List<Card> findCardsByAccountId(String accountId) {
        log.debug("Finding cards by account ID: {}", accountId);
        
        if (accountId == null || accountId.trim().isEmpty() || "0".equals(accountId)) {
            throw new IllegalArgumentException("Account ID is required");
        }
        
        return cardRepository.findByAccountId(accountId);
    }

    /**
     * Find active cards by account ID
     * Equivalent to filtering logic in COCRDLIC
     */
    @Transactional(readOnly = true)
    public List<Card> findActiveCardsByAccountId(String accountId) {
        log.debug("Finding active cards by account ID: {}", accountId);
        
        if (accountId == null || accountId.trim().isEmpty() || "0".equals(accountId)) {
            throw new IllegalArgumentException("Account ID is required");
        }
        
        return cardRepository.findActiveCardsByAccountId(accountId);
    }

    /**
     * Get all active cards - equivalent to COCRDLIC without filters
     */
    @Transactional(readOnly = true)
    public List<Card> findAllActiveCards() {
        log.debug("Finding all active cards");
        return cardRepository.findActiveCards();
    }

    /**
     * Get cards with pagination - equivalent to COCRDLIC screen paging
     */
    @Transactional(readOnly = true)
    public Page<Card> findCardsWithPaging(String accountFilter, String cardFilter, int page, int size) {
        log.debug("Finding cards with paging - account: {}, card: {}, page: {}, size: {}", 
                 accountFilter, cardFilter, page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        
        // Apply filters similar to COCRDLIC 9500-FILTER-RECORDS
        if (accountFilter != null && !accountFilter.trim().isEmpty() && !"0".equals(accountFilter)) {
            if (cardFilter != null && !cardFilter.trim().isEmpty() && !"0".equals(cardFilter)) {
                // Both filters provided
                return cardRepository.findByAccountIdAndCardNumber(accountFilter, cardFilter, pageable);
            } else {
                // Only account filter
                return cardRepository.findByAccountId(accountFilter, pageable);
            }
        } else if (cardFilter != null && !cardFilter.trim().isEmpty() && !"0".equals(cardFilter)) {
            // Only card filter
            return cardRepository.findByCardNumber(cardFilter, pageable);
        } else {
            // No filters - return all active cards
            return cardRepository.findByActiveStatus("Y", pageable);
        }
    }

    /**
     * Update card - equivalent to COCRDUPC functionality
     */
    public Card updateCard(Card card) {
        log.debug("Updating card: {}", card.getCardNumber());
        
        // Validate card exists
        if (!cardRepository.existsById(card.getCardNumber())) {
            throw new CardNotFoundException("Card not found for update: " + card.getCardNumber());
        }
        
        return cardRepository.save(card);
    }

    /**
     * Check if card exists and is active
     */
    @Transactional(readOnly = true)
    public boolean isCardActive(String cardNumber) {
        return cardRepository.existsByCardNumberAndActive(cardNumber);
    }

    /**
     * Validate card number format - equivalent to COBOL validation
     */
    public void validateCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Card number is required");
        }
        
        String trimmed = cardNumber.trim();
        if (trimmed.length() != 16) {
            throw new IllegalArgumentException("Card number must be 16 digits");
        }
        
        if (!trimmed.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must contain only digits");
        }
    }

    /**
     * Validate account ID format - equivalent to COBOL validation
     */
    public void validateAccountId(String accountId) {
        if (accountId == null || accountId.trim().isEmpty()) {
            throw new IllegalArgumentException("Account ID is required");
        }
        
        String trimmed = accountId.trim();
        if (trimmed.length() != 11) {
            throw new IllegalArgumentException("Account ID must be 11 digits");
        }
        
        if (!trimmed.matches("\\d{11}")) {
            throw new IllegalArgumentException("Account ID must contain only digits");
        }
        
        if ("00000000000".equals(trimmed)) {
            throw new IllegalArgumentException("Account ID cannot be all zeros");
        }
    }
}