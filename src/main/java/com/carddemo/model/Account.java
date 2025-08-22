package com.carddemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Account Entity - Translated from CVACT01Y.cpy
 * Represents account data structure (RECLN 300)
 */
@Entity
@Table(name = "ACCOUNT")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @Column(name = "ACCT_ID", length = 11)
    private String accountId;  // PIC 9(11)

    @NotNull
    @Column(name = "ACCT_ACTIVE_STATUS", length = 1)
    private String activeStatus;  // PIC X(01)

    @Column(name = "ACCT_CURR_BAL", precision = 12, scale = 2)
    private BigDecimal currentBalance;  // PIC S9(10)V99

    @Column(name = "ACCT_CREDIT_LIMIT", precision = 12, scale = 2)
    private BigDecimal creditLimit;  // PIC S9(10)V99

    @Column(name = "ACCT_CASH_CREDIT_LIMIT", precision = 12, scale = 2)
    private BigDecimal cashCreditLimit;  // PIC S9(10)V99

    @Column(name = "ACCT_OPEN_DATE")
    private LocalDate openDate;  // PIC X(10)

    @Column(name = "ACCT_EXPIRATION_DATE")
    private LocalDate expirationDate;  // PIC X(10)

    @Column(name = "ACCT_REISSUE_DATE")
    private LocalDate reissueDate;  // PIC X(10)

    @Column(name = "ACCT_CURR_CYC_CREDIT", precision = 12, scale = 2)
    private BigDecimal currentCycleCredit;  // PIC S9(10)V99

    @Column(name = "ACCT_CURR_CYC_DEBIT", precision = 12, scale = 2)
    private BigDecimal currentCycleDebit;  // PIC S9(10)V99

    @Column(name = "ACCT_ADDR_ZIP", length = 10)
    private String addressZip;  // PIC X(10)

    @Column(name = "ACCT_GROUP_ID", length = 10)
    private String groupId;  // PIC X(10)
}