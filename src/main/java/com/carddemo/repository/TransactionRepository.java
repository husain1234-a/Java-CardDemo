package com.carddemo.repository;

import com.carddemo.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Transaction entity
 * Replaces VSAM file access from mainframe
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {

    /**
     * Find transaction by transaction ID
     * Equivalent to VSAM KSDS key lookup
     */
    Optional<Transaction> findByTransactionId(String transactionId);

    /**
     * Find transactions by card number
     */
    List<Transaction> findByCardNumber(String cardNumber);

    /**
     * Find transactions by card number ordered by processed timestamp
     */
    @Query("SELECT t FROM Transaction t WHERE t.cardNumber = :cardNumber ORDER BY t.processedTimestamp DESC")
    List<Transaction> findByCardNumberOrderByProcessedTimestampDesc(@Param("cardNumber") String cardNumber);

    /**
     * Find transactions by transaction type
     */
    List<Transaction> findByTransactionTypeCode(String transactionTypeCode);

    /**
     * Find transactions by date range
     */
    @Query("SELECT t FROM Transaction t WHERE t.processedTimestamp BETWEEN :startDate AND :endDate")
    List<Transaction> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * Find transactions by card number and date range
     */
    @Query("SELECT t FROM Transaction t WHERE t.cardNumber = :cardNumber AND t.processedTimestamp BETWEEN :startDate AND :endDate ORDER BY t.processedTimestamp DESC")
    List<Transaction> findByCardNumberAndDateRange(@Param("cardNumber") String cardNumber, 
                                                    @Param("startDate") LocalDateTime startDate, 
                                                    @Param("endDate") LocalDateTime endDate);
    
    /**
     * Find transactions with pagination starting from a specific ID
     */
    @Query("SELECT t FROM Transaction t WHERE t.transactionId >= :startId ORDER BY t.transactionId")
    org.springframework.data.domain.Page<Transaction> findTransactionsFromId(@Param("startId") String startId, org.springframework.data.domain.Pageable pageable);
    
    /**
     * Find all transactions with pagination ordered by ID
     */
    @Query("SELECT t FROM Transaction t ORDER BY t.transactionId")
    org.springframework.data.domain.Page<Transaction> findAllTransactionsOrdered(org.springframework.data.domain.Pageable pageable);
    
    /**
     * Find maximum transaction ID for auto-increment
     */
    @Query("SELECT MAX(t.transactionId) FROM Transaction t")
    String findMaxTransactionId();
}