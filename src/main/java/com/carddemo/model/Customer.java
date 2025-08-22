package com.carddemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

/**
 * Customer Entity - Translated from CVCUS01Y.cpy
 * Represents customer data structure (RECLN 500)
 */
@Entity
@Table(name = "CUSTOMER")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    @Id
    @Column(name = "CUST_ID", length = 9)
    private String customerId;  // PIC 9(09)

    @NotNull
    @Column(name = "CUST_FIRST_NAME", length = 25)
    private String firstName;  // PIC X(25)

    @Column(name = "CUST_MIDDLE_NAME", length = 25)
    private String middleName;  // PIC X(25)

    @NotNull
    @Column(name = "CUST_LAST_NAME", length = 25)
    private String lastName;  // PIC X(25)

    @Column(name = "CUST_ADDR_LINE_1", length = 50)
    private String addressLine1;  // PIC X(50)

    @Column(name = "CUST_ADDR_LINE_2", length = 50)
    private String addressLine2;  // PIC X(50)

    @Column(name = "CUST_ADDR_LINE_3", length = 50)
    private String addressLine3;  // PIC X(50)

    @Column(name = "CUST_ADDR_STATE_CD", length = 2)
    private String stateCode;  // PIC X(02)

    @Column(name = "CUST_ADDR_COUNTRY_CD", length = 3)
    private String countryCode;  // PIC X(03)

    @Column(name = "CUST_ADDR_ZIP", length = 10)
    private String zip;  // PIC X(10)

    @Column(name = "CUST_PHONE_NUM_1", length = 15)
    private String phoneNumber1;  // PIC X(15)

    @Column(name = "CUST_PHONE_NUM_2", length = 15)
    private String phoneNumber2;  // PIC X(15)

    @Column(name = "CUST_SSN", length = 9)
    private String ssn;  // PIC 9(09)

    @Column(name = "CUST_GOVT_ISSUED_ID", length = 20)
    private String governmentIssuedId;  // PIC X(20)

    @Column(name = "CUST_DOB_YYYY_MM_DD")
    private LocalDate dateOfBirth;  // PIC X(10)

    @Column(name = "CUST_EFT_ACCOUNT_ID", length = 10)
    private String eftAccountId;  // PIC X(10)

    @Column(name = "CUST_PRI_CARD_HOLDER_IND", length = 1)
    private String primaryCardHolderIndicator;  // PIC X(01)

    @Column(name = "CUST_FICO_CREDIT_SCORE")
    private Integer ficoScore;  // PIC 9(03)
}