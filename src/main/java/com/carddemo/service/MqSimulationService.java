package com.carddemo.service;

import com.carddemo.dto.AccountDto;
import com.carddemo.model.Account;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * MQ Simulation Service - Simulates MQ integration for CDRD and CDRA transactions
 */
@Service
public class MqSimulationService {

    @Autowired
    private AccountService accountService;

    /**
     * Simulate system date inquiry via MQ (CDRD transaction)
     */
    public String getSystemDate() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * Simulate account details inquiry via MQ (CDRA transaction)
     */
    public AccountDto getAccountDetails(String accountId) {
        Account account = accountService.findAccountById(accountId);
        return convertToDto(account);
    }

    private AccountDto convertToDto(Account account) {
        AccountDto dto = new AccountDto();
        dto.setAccountId(account.getAccountId());
        dto.setActiveStatus(account.getActiveStatus());
        dto.setCurrentBalance(account.getCurrentBalance());
        dto.setCreditLimit(account.getCreditLimit());
        dto.setCashCreditLimit(account.getCashCreditLimit());
        dto.setOpenDate(account.getOpenDate());
        dto.setExpirationDate(account.getExpirationDate());
        dto.setReissueDate(account.getReissueDate());
        dto.setCurrentCycleCredit(account.getCurrentCycleCredit());
        dto.setCurrentCycleDebit(account.getCurrentCycleDebit());
        dto.setAddressZip(account.getAddressZip());
        dto.setGroupId(account.getGroupId());
        return dto;
    }

    /**
     * Simulate MQ message processing
     */
    public String processMessage(String messageType, String payload) {
        switch (messageType) {
            case "DATE_INQUIRY":
                return getSystemDate();
            case "ACCOUNT_INQUIRY":
                return payload; // Simplified response
            default:
                return "Unknown message type";
        }
    }
}