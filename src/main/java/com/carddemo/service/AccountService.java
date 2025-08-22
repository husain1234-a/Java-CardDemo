package com.carddemo.service;

import com.carddemo.model.Account;
import com.carddemo.repository.AccountRepository;
import com.carddemo.exception.AccountNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Account Service - Business logic for account operations
 * Translated from various COBOL account programs
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;

    /**
     * Find account by ID - equivalent to VSAM read operations
     * 
     * @param accountId Account ID to search
     * @return Account if found
     * @throws AccountNotFoundException if account not found
     */
    @Transactional(readOnly = true)
    public Account findAccountById(String accountId) {
        log.debug("Finding account by ID: {}", accountId);
        
        return accountRepository.findByAccountId(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + accountId));
    }

    /**
     * Get all active accounts
     * 
     * @return List of active accounts
     */
    @Transactional(readOnly = true)
    public List<Account> findActiveAccounts() {
        log.debug("Finding all active accounts");
        return accountRepository.findActiveAccounts();
    }

    /**
     * Update account - equivalent to VSAM rewrite operations
     * 
     * @param account Account to update
     * @return Updated account
     */
    public Account updateAccount(Account account) {
        log.debug("Updating account: {}", account.getAccountId());
        
        // Validate account exists
        if (!accountRepository.existsById(account.getAccountId())) {
            throw new AccountNotFoundException("Account not found for update: " + account.getAccountId());
        }
        
        return accountRepository.save(account);
    }

    /**
     * Create new account
     * 
     * @param account Account to create
     * @return Created account
     */
    public Account createAccount(Account account) {
        log.debug("Creating new account: {}", account.getAccountId());
        
        // Check if account already exists
        if (accountRepository.existsById(account.getAccountId())) {
            throw new IllegalArgumentException("Account already exists: " + account.getAccountId());
        }
        
        return accountRepository.save(account);
    }

    /**
     * Check if account exists and is active
     * 
     * @param accountId Account ID to check
     * @return true if account exists and is active
     */
    @Transactional(readOnly = true)
    public boolean isAccountActive(String accountId) {
        return accountRepository.existsByAccountIdAndActive(accountId);
    }

    /**
     * Find accounts by zip code
     * 
     * @param zip Zip code to search
     * @return List of accounts in the zip code
     */
    @Transactional(readOnly = true)
    public List<Account> findAccountsByZip(String zip) {
        log.debug("Finding accounts by zip: {}", zip);
        return accountRepository.findByAddressZip(zip);
    }
}