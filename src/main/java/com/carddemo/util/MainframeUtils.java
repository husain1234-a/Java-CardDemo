package com.carddemo.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Mainframe Utilities - Helper methods for mainframe-style data handling
 * Equivalent to COBOL utility functions and data conversions
 */
public class MainframeUtils {

    private static final DateTimeFormatter MAINFRAME_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter MAINFRAME_TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");

    /**
     * Pad string with spaces to specified length - equivalent to COBOL MOVE with SPACES
     * 
     * @param input Input string
     * @param length Target length
     * @return Padded string
     */
    public static String padWithSpaces(String input, int length) {
        if (input == null) {
            input = "";
        }
        if (input.length() >= length) {
            return input.substring(0, length);
        }
        return String.format("%-" + length + "s", input);
    }

    /**
     * Pad numeric string with zeros - equivalent to COBOL PIC 9 with leading zeros
     * 
     * @param input Input string
     * @param length Target length
     * @return Zero-padded string
     */
    public static String padWithZeros(String input, int length) {
        if (input == null) {
            input = "0";
        }
        if (input.length() >= length) {
            return input.substring(0, length);
        }
        return String.format("%0" + length + "d", Integer.parseInt(input));
    }

    /**
     * Convert string to uppercase and trim - equivalent to FUNCTION UPPER-CASE
     * 
     * @param input Input string
     * @return Uppercase trimmed string
     */
    public static String toUpperCaseTrim(String input) {
        if (input == null) {
            return "";
        }
        return input.toUpperCase().trim();
    }

    /**
     * Check if string is spaces or low-values - equivalent to COBOL condition
     * 
     * @param input Input string
     * @return true if string is empty, null, or all spaces
     */
    public static boolean isSpacesOrLowValues(String input) {
        return input == null || input.trim().isEmpty();
    }

    /**
     * Convert mainframe date string to LocalDate
     * 
     * @param dateString Date string in yyyy-MM-dd format
     * @return LocalDate object
     */
    public static LocalDate parseMainframeDate(String dateString) {
        if (isSpacesOrLowValues(dateString)) {
            return null;
        }
        try {
            return LocalDate.parse(dateString, MAINFRAME_DATE_FORMAT);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Convert LocalDate to mainframe date string
     * 
     * @param date LocalDate object
     * @return Date string in yyyy-MM-dd format
     */
    public static String formatMainframeDate(LocalDate date) {
        if (date == null) {
            return "";
        }
        return date.format(MAINFRAME_DATE_FORMAT);
    }

    /**
     * Convert mainframe timestamp string to LocalDateTime
     * 
     * @param timestampString Timestamp string
     * @return LocalDateTime object
     */
    public static LocalDateTime parseMainframeTimestamp(String timestampString) {
        if (isSpacesOrLowValues(timestampString)) {
            return null;
        }
        try {
            return LocalDateTime.parse(timestampString, MAINFRAME_TIMESTAMP_FORMAT);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Convert LocalDateTime to mainframe timestamp string
     * 
     * @param timestamp LocalDateTime object
     * @return Timestamp string
     */
    public static String formatMainframeTimestamp(LocalDateTime timestamp) {
        if (timestamp == null) {
            return "";
        }
        return timestamp.format(MAINFRAME_TIMESTAMP_FORMAT);
    }

    /**
     * Convert COMP-3 style decimal to BigDecimal
     * 
     * @param value String representation of decimal
     * @param scale Number of decimal places
     * @return BigDecimal value
     */
    public static BigDecimal parseComp3Decimal(String value, int scale) {
        if (isSpacesOrLowValues(value)) {
            return BigDecimal.ZERO;
        }
        try {
            BigDecimal decimal = new BigDecimal(value);
            return decimal.setScale(scale, BigDecimal.ROUND_HALF_UP);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

    /**
     * Format BigDecimal as COMP-3 style string
     * 
     * @param value BigDecimal value
     * @param totalDigits Total number of digits
     * @param scale Number of decimal places
     * @return Formatted string
     */
    public static String formatComp3Decimal(BigDecimal value, int totalDigits, int scale) {
        if (value == null) {
            value = BigDecimal.ZERO;
        }
        String format = "%0" + totalDigits + "." + scale + "f";
        return String.format(format, value);
    }
}