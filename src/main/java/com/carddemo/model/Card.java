package com.carddemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

/**
 * Card Entity - Translated from CVACT02Y.cpy
 * Represents card data structure (RECLN 150)
 */
@Entity
@Table(name = "CARD")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Card {

    @Id
    @Column(name = "CARD_NUM", length = 16)
    private String cardNumber;  // PIC X(16)

    @NotNull
    @Column(name = "CARD_ACCT_ID", length = 11)
    private String accountId;  // PIC 9(11)

    @Column(name = "CARD_CVV_CD", length = 3)
    private String cvvCode;  // PIC 9(03)

    @Column(name = "CARD_EMBOSSED_NAME", length = 50)
    private String embossedName;  // PIC X(50)

    @Column(name = "CARD_EXPIRATION_DATE")
    private LocalDate expirationDate;  // PIC X(10)

    @NotNull
    @Column(name = "CARD_ACTIVE_STATUS", length = 1)
    private String activeStatus;  // PIC X(01)

    // Relationship with Account
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CARD_ACCT_ID", insertable = false, updatable = false)
    private Account account;
}