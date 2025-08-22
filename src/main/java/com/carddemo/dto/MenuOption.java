package com.carddemo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Menu Option DTO - represents a menu item
 * Translated from CDEMO-MENU-OPT structure
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuOption {

    private Integer optionNumber;
    private String optionName;
    private String programName;
    private String userType;
    private String endpoint;
    private boolean available;

    public MenuOption(Integer optionNumber, String optionName, String programName, String userType, String endpoint) {
        this.optionNumber = optionNumber;
        this.optionName = optionName;
        this.programName = programName;
        this.userType = userType;
        this.endpoint = endpoint;
        this.available = true;
    }
}