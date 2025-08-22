package com.carddemo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

/**
 * Card DTO - Data Transfer Object for Card entity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardDto {

    private String cardNumber;
    private String accountId;
    private String cvvCode;
    private String embossedName;
    private LocalDate expirationDate;
    private String activeStatus;
}