package com.carddemo.controller;

import com.carddemo.dto.AccountDto;
import com.carddemo.model.Account;
import com.carddemo.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Account Controller - Handles account-related operations
 * Translated from various COBOL account programs (COACTVWC, COACTUPC, etc.)
 */
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Slf4j
public class AccountController {

    private final AccountService accountService;

    /**
     * Get account by ID - equivalent to CAVW transaction (COACTVWC)
     * 
     * @param accountId Account ID to retrieve
     * @return Account details
     */
    @GetMapping("/{accountId}")
    public ResponseEntity<AccountDto> getAccount(@PathVariable String accountId) {
        log.info("Retrieving account: {}", accountId);
        
        Account account = accountService.findAccountById(accountId);
        AccountDto accountDto = convertToDto(account);
        
        return ResponseEntity.ok(accountDto);
    }

    /**
     * Get all active accounts
     * 
     * @return List of active accounts
     */
    @GetMapping("/active")
    public ResponseEntity<List<AccountDto>> getActiveAccounts() {
        log.info("Retrieving all active accounts");
        
        List<Account> accounts = accountService.findActiveAccounts();
        List<AccountDto> accountDtos = accounts.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(accountDtos);
    }

    /**
     * Update account - equivalent to CAUP transaction (COACTUPC)
     * 
     * @param accountId Account ID to update
     * @param accountDto Updated account data
     * @return Updated account
     */
    @PutMapping("/{accountId}")
    public ResponseEntity<AccountDto> updateAccount(@PathVariable String accountId, 
                                                    @RequestBody AccountDto accountDto) {
        log.info("Updating account: {}", accountId);
        
        // Ensure the path variable matches the DTO
        accountDto.setAccountId(accountId);
        
        Account account = convertToEntity(accountDto);
        Account updatedAccount = accountService.updateAccount(account);
        AccountDto responseDto = convertToDto(updatedAccount);
        
        return ResponseEntity.ok(responseDto);
    }

    /**
     * Create new account
     * 
     * @param accountDto Account data to create
     * @return Created account
     */
    @PostMapping
    public ResponseEntity<AccountDto> createAccount(@RequestBody AccountDto accountDto) {
        log.info("Creating new account: {}", accountDto.getAccountId());
        
        Account account = convertToEntity(accountDto);
        Account createdAccount = accountService.createAccount(account);
        AccountDto responseDto = convertToDto(createdAccount);
        
        return ResponseEntity.ok(responseDto);
    }

    /**
     * Check if account is active
     * 
     * @param accountId Account ID to check
     * @return Account status
     */
    @GetMapping("/{accountId}/status")
    public ResponseEntity<Boolean> isAccountActive(@PathVariable String accountId) {
        log.info("Checking account status: {}", accountId);
        
        boolean isActive = accountService.isAccountActive(accountId);
        return ResponseEntity.ok(isActive);
    }

    /**
     * Convert Account entity to DTO
     */
    private AccountDto convertToDto(Account account) {
        return new AccountDto(
            account.getAccountId(),
            account.getActiveStatus(),
            account.getCurrentBalance(),
            account.getCreditLimit(),
            account.getCashCreditLimit(),
            account.getOpenDate(),
            account.getExpirationDate(),
            account.getReissueDate(),
            account.getCurrentCycleCredit(),
            account.getCurrentCycleDebit(),
            account.getAddressZip(),
            account.getGroupId()
        );
    }

    /**
     * Convert DTO to Account entity
     */
    private Account convertToEntity(AccountDto dto) {
        return new Account(
            dto.getAccountId(),
            dto.getActiveStatus(),
            dto.getCurrentBalance(),
            dto.getCreditLimit(),
            dto.getCashCreditLimit(),
            dto.getOpenDate(),
            dto.getExpirationDate(),
            dto.getReissueDate(),
            dto.getCurrentCycleCredit(),
            dto.getCurrentCycleDebit(),
            dto.getAddressZip(),
            dto.getGroupId()
        );
    }
}