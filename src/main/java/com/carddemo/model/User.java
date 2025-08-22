package com.carddemo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * User Entity - Translated from CSUSR01Y.cpy
 * Represents user security data structure
 */
@Entity
@Table(name = "SEC_USER")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @Column(name = "SEC_USR_ID", length = 8)
    private String userId;  // PIC X(08)

    @NotNull
    @Column(name = "SEC_USR_FNAME", length = 20)
    private String firstName;  // PIC X(20)

    @NotNull
    @Column(name = "SEC_USR_LNAME", length = 20)
    private String lastName;  // PIC X(20)

    @NotNull
    @Column(name = "SEC_USR_PWD", length = 8)
    private String password;  // PIC X(08)

    @NotNull
    @Column(name = "SEC_USR_TYPE", length = 1)
    private String userType;  // PIC X(01)

    /**
     * Check if user is admin type
     */
    public boolean isAdmin() {
        return "A".equals(userType);
    }

    /**
     * Check if user is regular user type
     */
    public boolean isRegularUser() {
        return "U".equals(userType);
    }
}