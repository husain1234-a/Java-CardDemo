package com.carddemo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

/**
 * Menu Response DTO - represents menu screen data
 * Equivalent to BMS map output structure
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuResponse {

    private String title;
    private String transactionId;
    private String programName;
    private String currentDate;
    private String currentTime;
    private String userId;
    private String userType;
    private List<MenuOption> menuOptions;
    private String message;
    private boolean isAdmin;

    public MenuResponse(String title, String userId, String userType, List<MenuOption> menuOptions, boolean isAdmin) {
        this.title = title;
        this.userId = userId;
        this.userType = userType;
        this.menuOptions = menuOptions;
        this.isAdmin = isAdmin;
        this.message = "";
    }
}