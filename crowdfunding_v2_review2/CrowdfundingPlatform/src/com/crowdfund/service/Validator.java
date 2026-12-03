package com.crowdfund.service;

import com.crowdfund.exception.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Pattern;

/**
 * Central place for input validation. Keeping the rules here (instead of
 * repeating them in every servlet) was one of the review suggestions.
 */
public final class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("100000000");

    private Validator() {
        // utility class
    }

    public static void requireText(String value, String field) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " is required.");
        }
        if (value.trim().length() > 150) {
            throw new ValidationException(field + " is too long.");
        }
    }

    public static String requireEmail(String value) throws ValidationException {
        requireText(value, "Email");
        String email = value.trim();
        if (!EMAIL.matcher(email).matches()) {
            throw new ValidationException("Please enter a valid email address.");
        }
        return email;
    }

    /** Reads a positive money amount with at most two decimal places. */
    public static BigDecimal parseAmount(String value, String field) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " is required.");
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number.");
        }
        if (amount.signum() <= 0) {
            throw new ValidationException(field + " must be greater than zero.");
        }
        if (amount.scale() > 2) {
            throw new ValidationException(field + " can have at most 2 decimal places.");
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new ValidationException(field + " is too large.");
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    public static int parseId(String value, String field) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " is required.");
        }
        try {
            int id = Integer.parseInt(value.trim());
            if (id <= 0) {
                throw new ValidationException(field + " must be a positive number.");
            }
            return id;
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a whole number.");
        }
    }
}
