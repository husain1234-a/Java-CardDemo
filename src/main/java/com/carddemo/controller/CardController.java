package com.carddemo.controller;

import com.carddemo.dto.CardDto;
import com.carddemo.dto.CardListResponse;
import com.carddemo.model.Card;
import com.carddemo.service.CardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Card Controller - Translated from COCRDLIC, COCRDSLC, COCRDUPC
 * Handles card-related operations
 * Equivalent to CCLI, CCDL, CCUP transactions in CICS
 */
@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@Slf4j
public class CardController {

    private final CardService cardService;

    /**
     * List cards - equivalent to COCRDLIC (CCLI transaction)
     * Supports filtering by account ID and card number with pagination
     */
    @GetMapping("/list")
    public ResponseEntity<CardListResponse> listCards(
            @RequestParam(required = false) String accountFilter,
            @RequestParam(required = false) String cardFilter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size) {
        
        log.info("Listing cards - account: {}, card: {}, page: {}, size: {}", 
                accountFilter, cardFilter, page, size);

        try {
            // Validate filters if provided - equivalent to COBOL validation
            if (accountFilter != null && !accountFilter.trim().isEmpty() && !"0".equals(accountFilter)) {
                cardService.validateAccountId(accountFilter);
            }
            
            if (cardFilter != null && !cardFilter.trim().isEmpty() && !"0".equals(cardFilter)) {
                cardService.validateCardNumber(cardFilter);
            }

            // Get paginated results - equivalent to COCRDLIC screen paging
            Page<Card> cardPage = cardService.findCardsWithPaging(accountFilter, cardFilter, page, size);
            
            List<CardDto> cardDtos = cardPage.getContent().stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());

            CardListResponse response = new CardListResponse();
            response.setCards(cardDtos);
            response.setAccountFilter(accountFilter);
            response.setCardFilter(cardFilter);
            response.setPageNumber(page + 1); // Display as 1-based
            response.setHasNextPage(cardPage.hasNext());
            response.setTotalRecords((int) cardPage.getTotalElements());
            
            if (cardDtos.isEmpty()) {
                response.setMessage("No records found for this search condition");
            } else {
                response.setMessage("Type S for detail, U to update any record");
            }

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException ex) {
            log.warn("Invalid card list request: {}", ex.getMessage());
            
            CardListResponse errorResponse = new CardListResponse();
            errorResponse.setMessage(ex.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);

        } catch (Exception ex) {
            log.error("Error listing cards: {}", ex.getMessage());
            throw ex;
        }
    }

    /**
     * View card details - equivalent to COCRDSLC (CCDL transaction)
     */
    @GetMapping("/view/{cardNumber}")
    public ResponseEntity<CardDto> viewCard(@PathVariable String cardNumber) {
        log.info("Viewing card: {}", cardNumber);

        try {
            // Validate card number format
            cardService.validateCardNumber(cardNumber);
            
            // Find card - equivalent to 9100-GETCARD-BYACCTCARD
            Card card = cardService.findByCardNumber(cardNumber);
            CardDto cardDto = convertToDto(card);
            
            return ResponseEntity.ok(cardDto);

        } catch (Exception ex) {
            log.error("Error viewing card {}: {}", cardNumber, ex.getMessage());
            throw ex;
        }
    }

    /**
     * View card by account and card number - equivalent to COCRDSLC with both parameters
     */
    @GetMapping("/view")
    public ResponseEntity<CardDto> viewCardByAccountAndCard(
            @RequestParam String accountId,
            @RequestParam String cardNumber) {
        
        log.info("Viewing card by account {} and card {}", accountId, cardNumber);

        try {
            // Validate inputs - equivalent to COBOL validation
            cardService.validateAccountId(accountId);
            cardService.validateCardNumber(cardNumber);
            
            // Find card
            Card card = cardService.findByCardNumber(cardNumber);
            
            // Verify account matches
            if (!accountId.equals(card.getAccountId())) {
                throw new IllegalArgumentException("Card does not belong to specified account");
            }
            
            CardDto cardDto = convertToDto(card);
            return ResponseEntity.ok(cardDto);

        } catch (Exception ex) {
            log.error("Error viewing card by account and card: {}", ex.getMessage());
            throw ex;
        }
    }

    /**
     * Update card - equivalent to COCRDUPC (CCUP transaction)
     */
    @PutMapping("/update/{cardNumber}")
    public ResponseEntity<CardDto> updateCard(@PathVariable String cardNumber, 
                                             @RequestBody CardDto cardDto) {
        log.info("Updating card: {}", cardNumber);

        try {
            // Validate card number format
            cardService.validateCardNumber(cardNumber);
            
            // Ensure path variable matches DTO
            cardDto.setCardNumber(cardNumber);
            
            Card card = convertToEntity(cardDto);
            Card updatedCard = cardService.updateCard(card);
            CardDto responseDto = convertToDto(updatedCard);
            
            return ResponseEntity.ok(responseDto);

        } catch (Exception ex) {
            log.error("Error updating card {}: {}", cardNumber, ex.getMessage());
            throw ex;
        }
    }

    /**
     * Get cards by account ID - equivalent to COCRDLIC with account filter
     */
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<CardDto>> getCardsByAccount(@PathVariable String accountId) {
        log.info("Getting cards for account: {}", accountId);

        try {
            // Validate account ID
            cardService.validateAccountId(accountId);
            
            List<Card> cards = cardService.findActiveCardsByAccountId(accountId);
            List<CardDto> cardDtos = cards.stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(cardDtos);

        } catch (Exception ex) {
            log.error("Error getting cards for account {}: {}", accountId, ex.getMessage());
            throw ex;
        }
    }

    /**
     * Check card status
     */
    @GetMapping("/{cardNumber}/status")
    public ResponseEntity<Boolean> isCardActive(@PathVariable String cardNumber) {
        log.info("Checking card status: {}", cardNumber);
        
        try {
            cardService.validateCardNumber(cardNumber);
            boolean isActive = cardService.isCardActive(cardNumber);
            return ResponseEntity.ok(isActive);
        } catch (Exception ex) {
            log.error("Error checking card status {}: {}", cardNumber, ex.getMessage());
            throw ex;
        }
    }

    /**
     * Convert Card entity to DTO
     */
    private CardDto convertToDto(Card card) {
        return new CardDto(
            card.getCardNumber(),
            card.getAccountId(),
            card.getCvvCode(),
            card.getEmbossedName(),
            card.getExpirationDate(),
            card.getActiveStatus()
        );
    }

    /**
     * Convert DTO to Card entity
     */
    private Card convertToEntity(CardDto dto) {
        Card card = new Card();
        card.setCardNumber(dto.getCardNumber());
        card.setAccountId(dto.getAccountId());
        card.setCvvCode(dto.getCvvCode());
        card.setEmbossedName(dto.getEmbossedName());
        card.setExpirationDate(dto.getExpirationDate());
        card.setActiveStatus(dto.getActiveStatus());
        return card;
    }
}