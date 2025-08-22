package com.carddemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Transaction Entity - Translated from CVTRA05Y.cpy
 * Represents transaction data structure (RECLN 350)
 */
@Entity
@Table(name = "TRANSACTION")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @Column(name = "TRAN_ID", length = 16)
    private String transactionId;  // PIC X(16)

    @NotNull
    @Column(name = "TRAN_TYPE_CD", length = 2)
    private String transactionTypeCode;  // PIC X(02)

    @Column(name = "TRAN_CAT_CD", length = 4)
    private String categoryCode;  // PIC X(04)

    @Column(name = "TRAN_SOURCE", length = 10)
    private String source;  // PIC X(10)

    @Column(name = "TRAN_DESC", length = 100)
    private String description;  // PIC X(100)

    @Column(name = "TRAN_AMT", precision = 11, scale = 2)
    private BigDecimal amount;  // PIC S9(09)V99

    @Column(name = "TRAN_MERCHANT_ID", length = 9)
    private String merchantId;  // PIC 9(09)

    @Column(name = "TRAN_MERCHANT_NAME", length = 50)
    private String merchantName;  // PIC X(50)

    @Column(name = "TRAN_MERCHANT_CITY", length = 50)
    private String merchantCity;  // PIC X(50)

    @Column(name = "TRAN_MERCHANT_ZIP", length = 10)
    private String merchantZip;  // PIC X(10)

    @NotNull
    @Column(name = "TRAN_CARD_NUM", length = 16)
    private String cardNumber;  // PIC X(16)

    @Column(name = "TRAN_ORIG_TS")
    private LocalDateTime originalTimestamp;  // PIC X(26)

    @Column(name = "TRAN_PROC_TS")
    private LocalDateTime processedTimestamp;  // PIC X(26)

    // Relationship with Card
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "TRAN_CARD_NUM", insertable = false, updatable = false)
    private Card card;
}