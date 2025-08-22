package com.carddemo.service;

import com.carddemo.dto.MenuOption;
import com.carddemo.dto.MenuResponse;
import com.carddemo.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Menu Service - Translated from COMEN01C and COADM01C
 * Handles menu generation and navigation logic
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MenuService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM/dd/yy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    /**
     * Get main menu for regular users - equivalent to COMEN01C
     * Translated from COMEN02Y.cpy menu options
     */
    public MenuResponse getMainMenu(User user) {
        log.debug("Building main menu for user: {}", user.getUserId());

        List<MenuOption> menuOptions = buildMainMenuOptions();
        
        MenuResponse response = new MenuResponse(
            "CardDemo - Main Menu",
            user.getUserId(),
            user.getUserType(),
            menuOptions,
            false
        );

        populateHeaderInfo(response, "CM00", "COMEN01C");
        return response;
    }

    /**
     * Get admin menu for admin users - equivalent to COADM01C
     * Translated from COADM02Y.cpy menu options
     */
    public MenuResponse getAdminMenu(User user) {
        log.debug("Building admin menu for user: {}", user.getUserId());

        List<MenuOption> menuOptions = buildAdminMenuOptions();
        
        MenuResponse response = new MenuResponse(
            "CardDemo - Admin Menu",
            user.getUserId(),
            user.getUserType(),
            menuOptions,
            true
        );

        populateHeaderInfo(response, "CA00", "COADM01C");
        return response;
    }

    /**
     * Process menu option selection - equivalent to PROCESS-ENTER-KEY
     */
    public String processMenuOption(Integer option, User user) {
        log.debug("Processing menu option {} for user {}", option, user.getUserId());

        if (user.isAdmin()) {
            return processAdminMenuOption(option);
        } else {
            return processMainMenuOption(option, user);
        }
    }

    /**
     * Build main menu options - equivalent to COMEN02Y.cpy data
     */
    private List<MenuOption> buildMainMenuOptions() {
        List<MenuOption> options = new ArrayList<>();
        
        options.add(new MenuOption(1, "Account View", "COACTVWC", "U", "/api/accounts/view"));
        options.add(new MenuOption(2, "Account Update", "COACTUPC", "U", "/api/accounts/update"));
        options.add(new MenuOption(3, "Credit Card List", "COCRDLIC", "U", "/api/cards/list"));
        options.add(new MenuOption(4, "Credit Card View", "COCRDSLC", "U", "/api/cards/view"));
        options.add(new MenuOption(5, "Credit Card Update", "COCRDUPC", "U", "/api/cards/update"));
        options.add(new MenuOption(6, "Transaction List", "COTRN00C", "U", "/api/transactions/list"));
        options.add(new MenuOption(7, "Transaction View", "COTRN01C", "U", "/api/transactions/view"));
        options.add(new MenuOption(8, "Transaction Add", "COTRN02C", "U", "/api/transactions/add"));
        options.add(new MenuOption(9, "Transaction Reports", "CORPT00C", "U", "/api/reports/transactions"));
        options.add(new MenuOption(10, "Bill Payment", "COBIL00C", "U", "/api/billing/payment"));
        options.add(new MenuOption(11, "Pending Authorization View", "COPAUS0C", "U", "/api/authorizations/pending"));

        return options;
    }

    /**
     * Build admin menu options - equivalent to COADM02Y.cpy data
     */
    private List<MenuOption> buildAdminMenuOptions() {
        List<MenuOption> options = new ArrayList<>();
        
        options.add(new MenuOption(1, "User List (Security)", "COUSR00C", "A", "/api/admin/users/list"));
        options.add(new MenuOption(2, "User Add (Security)", "COUSR01C", "A", "/api/admin/users/add"));
        options.add(new MenuOption(3, "User Update (Security)", "COUSR02C", "A", "/api/admin/users/update"));
        options.add(new MenuOption(4, "User Delete (Security)", "COUSR03C", "A", "/api/admin/users/delete"));
        options.add(new MenuOption(5, "Transaction Type List/Update (Db2)", "COTRTLIC", "A", "/api/admin/transaction-types/list"));
        options.add(new MenuOption(6, "Transaction Type Maintenance (Db2)", "COTRTUPC", "A", "/api/admin/transaction-types/maintenance"));

        return options;
    }

    /**
     * Process main menu option selection
     */
    private String processMainMenuOption(Integer option, User user) {
        // Validate option range - equivalent to COBOL validation
        if (option < 1 || option > 11) {
            throw new IllegalArgumentException("Please enter a valid option number...");
        }

        // Map option to endpoint - equivalent to XCTL logic
        switch (option) {
            case 1: return "/api/accounts/view";
            case 2: return "/api/accounts/update";
            case 3: return "/api/cards/list";
            case 4: return "/api/cards/view";
            case 5: return "/api/cards/update";
            case 6: return "/api/transactions/list";
            case 7: return "/api/transactions/view";
            case 8: return "/api/transactions/add";
            case 9: return "/api/reports/transactions";
            case 10: return "/api/billing/payment";
            case 11: return "/api/authorizations/pending";
            default: throw new IllegalArgumentException("Invalid option selected");
        }
    }

    /**
     * Process admin menu option selection
     */
    private String processAdminMenuOption(Integer option) {
        // Validate option range - equivalent to COBOL validation
        if (option < 1 || option > 6) {
            throw new IllegalArgumentException("Please enter a valid option number...");
        }

        // Map option to endpoint - equivalent to XCTL logic
        switch (option) {
            case 1: return "/api/admin/users/list";
            case 2: return "/api/admin/users/add";
            case 3: return "/api/admin/users/update";
            case 4: return "/api/admin/users/delete";
            case 5: return "/api/admin/transaction-types/list";
            case 6: return "/api/admin/transaction-types/maintenance";
            default: throw new IllegalArgumentException("Invalid option selected");
        }
    }

    /**
     * Populate header information - equivalent to POPULATE-HEADER-INFO
     */
    private void populateHeaderInfo(MenuResponse response, String transactionId, String programName) {
        LocalDateTime now = LocalDateTime.now();
        
        response.setTransactionId(transactionId);
        response.setProgramName(programName);
        response.setCurrentDate(now.format(DATE_FORMAT));
        response.setCurrentTime(now.format(TIME_FORMAT));
    }
}