package com.carddemo.repository;

import com.carddemo.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Account entity
 * Replaces VSAM file access from mainframe
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, String> {

    /**
     * Find account by account ID
     * Equivalent to VSAM KSDS key lookup
     */
    Optional<Account> findByAccountId(String accountId);

    /**
     * Find active accounts
     */
    @Query("SELECT a FROM Account a WHERE a.activeStatus = 'Y'")
    List<Account> findActiveAccounts();

    /**
     * Find accounts by zip code
     */
    List<Account> findByAddressZip(String zip);

    /**
     * Find accounts by group ID
     */
    List<Account> findByGroupId(String groupId);

    /**
     * Check if account exists and is active
     */
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Account a WHERE a.accountId = :accountId AND a.activeStatus = 'Y'")
    boolean existsByAccountIdAndActive(@Param("accountId") String accountId);
}