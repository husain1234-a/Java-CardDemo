package com.carddemo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

/**
 * Menu Request DTO - represents menu option selection
 * Equivalent to BMS map input structure
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuRequest {

    @NotNull(message = "Option is required")
    @Min(value = 1, message = "Option must be at least 1")
    @Max(value = 12, message = "Option must not exceed 12")
    private Integer option;

    private String userId;
}