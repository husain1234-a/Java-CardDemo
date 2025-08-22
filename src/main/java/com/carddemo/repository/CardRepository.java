package com.carddemo.repository;

import com.carddemo.model.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Card entity
 * Replaces VSAM file access from mainframe
 */
@Repository
public interface CardRepository extends JpaRepository<Card, String> {

    /**
     * Find card by card number
     * Equivalent to VSAM KSDS key lookup
     */
    Optional<Card> findByCardNumber(String cardNumber);

    /**
     * Find cards by account ID
     */
    List<Card> findByAccountId(String accountId);

    /**
     * Find active cards by account ID
     */
    @Query("SELECT c FROM Card c WHERE c.accountId = :accountId AND c.activeStatus = 'Y'")
    List<Card> findActiveCardsByAccountId(@Param("accountId") String accountId);

    /**
     * Find active cards
     */
    @Query("SELECT c FROM Card c WHERE c.activeStatus = 'Y'")
    List<Card> findActiveCards();

    /**
     * Check if card exists and is active
     */
    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Card c WHERE c.cardNumber = :cardNumber AND c.activeStatus = 'Y'")
    boolean existsByCardNumberAndActive(@Param("cardNumber") String cardNumber);

    // Pagination methods for COCRDLIC equivalent
    Page<Card> findByAccountId(String accountId, Pageable pageable);
    
    Page<Card> findByCardNumber(String cardNumber, Pageable pageable);
    
    @Query("SELECT c FROM Card c WHERE c.accountId = :accountId AND c.cardNumber = :cardNumber")
    Page<Card> findByAccountIdAndCardNumber(@Param("accountId") String accountId, 
                                            @Param("cardNumber") String cardNumber, 
                                            Pageable pageable);
    
    Page<Card> findByActiveStatus(String activeStatus, Pageable pageable);
    
    /**
     * Check if card exists by card number
     */
    boolean existsByCardNumber(String cardNumber);
}