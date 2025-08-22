package com.carddemo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

/**
 * Card List Response DTO - equivalent to COCRDLIC screen data
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardListResponse {

    private List<CardDto> cards;
    private String accountFilter;
    private String cardFilter;
    private Integer pageNumber;
    private boolean hasNextPage;
    private String message;
    private Integer totalRecords;

    public CardListResponse(List<CardDto> cards, String message) {
        this.cards = cards;
        this.message = message;
        this.totalRecords = cards != null ? cards.size() : 0;
    }
}