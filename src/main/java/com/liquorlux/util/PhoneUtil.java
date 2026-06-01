package com.liquorlux.util;

public final class PhoneUtil {

    private PhoneUtil() {}

    /**
     * Normalizes phone to E.164 format for SMS APIs.
     * Examples: 9876543210 -> +919876543210, +919876543210 -> +919876543210
     */
    public static String toE164(String phone, String defaultCountryCode) {
        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Phone number is required");
        }

        String digits = phone.replaceAll("[^0-9+]", "");

        if (digits.startsWith("+")) {
            return digits;
        }

        if (digits.startsWith("00")) {
            return "+" + digits.substring(2);
        }

        String cc = defaultCountryCode.startsWith("+") ? defaultCountryCode : "+" + defaultCountryCode;

        if (digits.startsWith("91") && digits.length() == 12) {
            return "+" + digits;
        }

        if (digits.length() == 10) {
            return cc + digits;
        }

        if (digits.length() > 10) {
            return "+" + digits;
        }

        return cc + digits;
    }

    /** Strip to digits only for DB storage (10-digit Indian mobile) */
    public static String normalizeForStorage(String phone) {
        String digits = phone.replaceAll("[^0-9]", "");
        if (digits.length() > 10 && digits.startsWith("91")) {
            return digits.substring(digits.length() - 10);
        }
        return digits;
    }
}
