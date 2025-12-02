package com.customer.ticket_support.utils;



/**
 * Validator class meant for to check Null Validations
 */
public class Validator {

    public static boolean isValid(Object object) {
        return object != null;
    }

    public static boolean isValid(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValid(Long value) {
        return value != null && value >= 0;
    }

    public static boolean isValid(Integer value) {
        return value != null && value >= 0;
    }
}
